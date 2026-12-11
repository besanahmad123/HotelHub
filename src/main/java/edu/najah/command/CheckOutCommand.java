package edu.najah.command;

import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;
import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.service.BookingService;
import edu.najah.service.HousekeepingService;

public class CheckOutCommand implements BookingCommand {

    private final BookingService bookingService;
    private final HousekeepingService housekeepingService;
    private final String bookingId;

    public CheckOutCommand(
            BookingService bookingService,
            HousekeepingService housekeepingService,
            String bookingId) {
        this.bookingService = bookingService;
        this.housekeepingService = housekeepingService;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        bookingService.checkOut(bookingId);
    }

    @Override
    public void undo() {
        Booking booking = bookingService.getBooking(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        if (booking.getStatus() != BookingStatus.CHECKED_OUT) {
            throw new IllegalStateException("Cannot undo check-out for booking: " + bookingId);
        }

        Room room = booking.getRoom();
        if (room.getStatus() != RoomStatus.DIRTY) {
            throw new IllegalStateException("Cannot undo check-out: room " + room.getRoomNumber() + " is no longer dirty");
        }

        housekeepingService.cleanRoom(room.getRoomNumber());
        booking.setStatus(BookingStatus.CHECKED_IN);
        room.setStatus(RoomStatus.OCCUPIED);
    }

    @Override
    public String getDescription() {
        return "Check-out booking " + bookingId;
    }
}