package edu.najah.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.najah.audit.AuditLog;
import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;
import edu.najah.model.DateRange;
import edu.najah.model.Email;
import edu.najah.model.Guest;
import edu.najah.model.MembershipLevel;
import edu.najah.model.Money;
import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.model.RoomType;
import edu.najah.pricing.PricingService;
import edu.najah.pricing.StandardPricingPolicy;
import edu.najah.repository.BookingRepository;
import edu.najah.repository.InMemoryBookingRepository;
import edu.najah.repository.InMemoryRoomRepository;
import edu.najah.repository.RoomRepository;
import edu.najah.service.BookingService;
import edu.najah.service.HousekeepingService;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CommandHistoryTest {

    private RoomRepository roomRepository;
    private BookingRepository bookingRepository;
    private HousekeepingService housekeepingService;
    private BookingService bookingService;
    private AuditLog auditLog;
    private CommandHistory history;
    private Guest guest;
    private DateRange range;

    @BeforeEach
    void setUp() {
        roomRepository = new InMemoryRoomRepository();
        bookingRepository = new InMemoryBookingRepository();
        housekeepingService = new HousekeepingService(roomRepository);
        PricingService pricingService = new PricingService(new StandardPricingPolicy());
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-10T10:00:00Z"), ZoneOffset.UTC);

        bookingService = new BookingService(
                roomRepository,
                bookingRepository,
                pricingService,
                housekeepingService,
                null,
                fixedClock);

        roomRepository.save(new Room(101, RoomType.SINGLE, new Money(java.math.BigDecimal.valueOf(50))));
        guest = new Guest("G1", "Ahmad", new Email("ahmad@test.com"), MembershipLevel.REGULAR);
        range = new DateRange(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 18));

        auditLog = new AuditLog();
        history = new CommandHistory(auditLog);
    }

    @Test
    void testCreateBookingUndoAndRedo() {
        BookingCommand createCmd = new CreateBookingCommand(
                bookingService, "B1", guest, 101, range, Collections.emptyList());

        history.executeCommand(createCmd);
        Booking booking = bookingService.getBooking("B1").orElseThrow();
        assertEquals(BookingStatus.PENDING, booking.getStatus());

        history.undo();
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());

        history.redo();
        assertEquals(BookingStatus.PENDING, booking.getStatus());
    }

    @Test
    void testCheckInUndo() {
        bookingService.createBooking("B2", guest, 101, range, Collections.emptyList());
        bookingService.confirmBooking("B2");

        BookingCommand checkInCmd = new CheckInCommand(bookingService, "B2");
        history.executeCommand(checkInCmd);

        Booking booking = bookingService.getBooking("B2").orElseThrow();
        Room room = roomRepository.findByRoomNumber(101).orElseThrow();
        assertEquals(BookingStatus.CHECKED_IN, booking.getStatus());
        assertEquals(RoomStatus.OCCUPIED, room.getStatus());

        history.undo();
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(RoomStatus.AVAILABLE, room.getStatus());
    }

    @Test
    void testCheckOutUndoRestoresRoomAndRemovesDirtyStatus() {
        bookingService.createBooking("B3", guest, 101, range, Collections.emptyList());
        bookingService.confirmBooking("B3");
        bookingService.checkIn("B3");

        BookingCommand checkOutCmd = new CheckOutCommand(bookingService, housekeepingService, "B3");
        history.executeCommand(checkOutCmd);

        Booking booking = bookingService.getBooking("B3").orElseThrow();
        Room room = roomRepository.findByRoomNumber(101).orElseThrow();
        assertEquals(BookingStatus.CHECKED_OUT, booking.getStatus());
        assertEquals(RoomStatus.DIRTY, room.getStatus());
        assertEquals(1, housekeepingService.getDirtyRooms().size());

        history.undo();
        assertEquals(BookingStatus.CHECKED_IN, booking.getStatus());
        assertEquals(RoomStatus.OCCUPIED, room.getStatus());
        assertTrue(housekeepingService.getDirtyRooms().isEmpty());
    }

    @Test
    void testCancelUnpaidBookingCanBeUndone() {
        bookingService.createBooking("B4", guest, 101, range, Collections.emptyList());

        BookingCommand cancelCmd = new CancelBookingCommand(bookingService, "B4", false);
        history.executeCommand(cancelCmd);
        assertEquals(BookingStatus.CANCELLED, bookingService.getBooking("B4").orElseThrow().getStatus());

        history.undo();
        assertEquals(BookingStatus.PENDING, bookingService.getBooking("B4").orElseThrow().getStatus());
    }
    @Test
    void testCancelRefundedBookingCannotBeUndone() {
        bookingService.createBooking("B5", guest, 101, range, Collections.emptyList());
        bookingService.confirmBooking("B5");

        BookingCommand cancelCmd = new CancelBookingCommand(bookingService, "B5", true);
        history.executeCommand(cancelCmd);

        assertThrows(IllegalStateException.class, () -> history.undo());
        assertTrue(history.canUndo());
        assertEquals(BookingStatus.CANCELLED, bookingService.getBooking("B5").orElseThrow().getStatus());
    }

    @Test
    void testAuditLogRecordsExecuteUndoAndRedo() {
        BookingCommand cmd = new CreateBookingCommand(
                bookingService, "B6", guest, 101, range, Collections.emptyList());

        history.executeCommand(cmd);
        history.undo();
        history.redo();

        assertEquals(3, auditLog.getEntries().size());
        assertTrue(auditLog.getEntries().get(0).startsWith("EXECUTE:"));
        assertTrue(auditLog.getEntries().get(1).startsWith("UNDO:"));
        assertTrue(auditLog.getEntries().get(2).startsWith("REDO:"));
        assertFalse(history.canRedo());
    }
    @Test
    void testRedoCreateBookingFailsIfRoomBookedByAnotherGuest() {
        BookingCommand cmd1 = new CreateBookingCommand(
                bookingService, "B7", guest, 101, range, Collections.emptyList());

        history.executeCommand(cmd1);
        history.undo();

        // Another guest books room 101 for the same dates
        bookingService.createBooking("B8", guest, 101, range, Collections.emptyList());

        assertThrows(IllegalStateException.class, () -> history.redo());
        assertTrue(history.canRedo());
    }

    @Test
    void testUndoCancelFailsIfRoomBookedByAnotherGuest() {
        bookingService.createBooking("B9", guest, 101, range, Collections.emptyList());

        BookingCommand cancelCmd = new CancelBookingCommand(bookingService, "B9", false);
        history.executeCommand(cancelCmd);

        // Another guest books room 101 for the same dates
        bookingService.createBooking("B10", guest, 101, range, Collections.emptyList());

        assertThrows(IllegalStateException.class, () -> history.undo());
        assertTrue(history.canUndo());
    }
    @Test
    void testUndoCancelCheckedInBookingPreventsPartialStateChange() {
        bookingService.createBooking("B11", guest, 101, range, Collections.emptyList());
        bookingService.confirmBooking("B11");
        bookingService.checkIn("B11");

        BookingCommand cancelCmd = new CancelBookingCommand(bookingService, "B11", false);
        history.executeCommand(cancelCmd);

        // Room becomes DIRTY upon cancelling a CHECKED_IN booking, so restoring CHECKED_IN should fail cleanly
        assertThrows(IllegalStateException.class, () -> history.undo());
        assertEquals(BookingStatus.CANCELLED, bookingService.getBooking("B11").orElseThrow().getStatus());
        assertTrue(history.canUndo());

        // Once room is cleaned and AVAILABLE, undo succeeds and restores both booking and room status
        housekeepingService.cleanRoom(101);
        history.undo();
        assertEquals(BookingStatus.CHECKED_IN, bookingService.getBooking("B11").orElseThrow().getStatus());
        assertEquals(RoomStatus.OCCUPIED, roomRepository.findByRoomNumber(101).orElseThrow().getStatus());
    }
}