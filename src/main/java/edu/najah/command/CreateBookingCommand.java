package edu.najah.command;

import edu.najah.exception.RoomNotAvailableException;
import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;
import edu.najah.model.DateRange;
import edu.najah.model.Guest;
import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.pricing.ExtraType;
import edu.najah.service.BookingService;
import java.util.List;
import java.util.Optional;

public class CreateBookingCommand implements BookingCommand {

    private final BookingService bookingService;
    private final String bookingId;
    private final Guest guest;
    private final int roomNumber;
    private final DateRange dateRange;
    private final List<ExtraType> extras;

    public CreateBookingCommand(
            BookingService bookingService,
            String bookingId,
            Guest guest,
            int roomNumber,
            DateRange dateRange,
            List<ExtraType> extras) {
        this.bookingService = bookingService;
        this.bookingId = bookingId;
        this.guest = guest;
        this.roomNumber = roomNumber;
        this.dateRange = dateRange;
        this.extras = extras;
    }

    @Override
    public void execute() {
        Optional<Booking> existing = bookingService.getBooking(bookingId);
        if (existing.isPresent() && existing.get().getStatus() == BookingStatus.CANCELLED) {
            Booking booking = existing.get();
            Room room = booking.getRoom();
            if (room.getStatus() == RoomStatus.MAINTENANCE) {
                throw new RoomNotAvailableException("Room " + roomNumber + " is currently under maintenance");
            }
            if (!bookingService.isRoomAvailableForRange(roomNumber, dateRange)) {
                throw new RoomNotAvailableException("Room " + roomNumber + " is not available for " + dateRange);
            }
            booking.setStatus(BookingStatus.PENDING);
            return;
        }
        bookingService.createBooking(bookingId, guest, roomNumber, dateRange, extras);
    }

    @Override
    public void undo() {
        bookingService.cancelBooking(bookingId);
    }

    @Override
    public String getDescription() {
        return "Create booking " + bookingId;
    }
}