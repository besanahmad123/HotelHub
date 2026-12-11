package edu.najah.model;

import edu.najah.exception.InvalidStateTransitionException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BookingTest {

    private Guest guest;
    private Room room;
    private DateRange dates;
    private Money price;

    @BeforeEach
    public void setUp() {
        guest = new Guest("G1", "Ranad", new Email("ranad@gmail.com"), MembershipLevel.GOLD);
        room = new Room(101, RoomType.DOUBLE, new Money(new BigDecimal("100.00")));
        dates = new DateRange(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 4));
        price = new Money(new BigDecimal("300.00"));
    }

    @Test
    public void testInitialBookingStatusIsPending() {
        Booking booking = new Booking("B1", guest, room, dates, price);
        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertTrue(booking.isActive());
    }

    @Test
    public void testNormalBookingLifecycle() {
        Booking booking = new Booking("B1", guest, room, dates, price);

        booking.confirm();
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());

        booking.checkIn();
        assertEquals(BookingStatus.CHECKED_IN, booking.getStatus());

        booking.checkOut();
        assertEquals(BookingStatus.CHECKED_OUT, booking.getStatus());
        assertFalse(booking.isActive());
    }

    @Test
    public void testCheckInBeforeConfirmThrowsException() {
        Booking booking = new Booking("B1", guest, room, dates, price);
        assertThrows(InvalidStateTransitionException.class, () -> {
            booking.checkIn();
        });
    }

    @Test
    public void testCancelBooking() {
        Booking booking = new Booking("B1", guest, room, dates, price);
        booking.confirm();
        booking.cancel();

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertFalse(booking.isActive());
    }

    @Test
    public void testCannotCancelCheckedOutBooking() {
        Booking booking = new Booking("B1", guest, room, dates, price);
        booking.confirm();
        booking.checkIn();
        booking.checkOut();

        assertThrows(InvalidStateTransitionException.class, () -> {
            booking.cancel();
        });
    }

    @Test
    public void testMarkNoShow() {
        Booking booking = new Booking("B1", guest, room, dates, price);
        booking.confirm();
        booking.markNoShow();

        assertEquals(BookingStatus.NO_SHOW, booking.getStatus());
        assertFalse(booking.isActive());
    }
}