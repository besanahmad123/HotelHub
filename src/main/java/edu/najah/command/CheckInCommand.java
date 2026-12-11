package edu.najah.command;

import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;
import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.service.BookingService;

public class CheckInCommand implements BookingCommand {

    private final BookingService bookingService;
    private final String bookingId;

    public CheckInCommand(BookingService bookingService, String bookingId) {
        this.bookingService = bookingService;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        bookingService.checkIn(bookingId);
    }

    @Override
    public void undo() {
        Booking booking = bookingService.getBooking(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new IllegalStateException("Cannot undo check-in for booking: " + bookingId);
        }

        Room room = booking.getRoom();
        if (room.getStatus() != RoomStatus.OCCUPIED) {
            throw new IllegalStateException("Cannot undo check-in: room " + room.getRoomNumber() + " is not occupied");
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        room.setStatus(RoomStatus.AVAILABLE);
    }

    @Override
    public String getDescription() {
        return "Check-in booking " + bookingId;
    }
}