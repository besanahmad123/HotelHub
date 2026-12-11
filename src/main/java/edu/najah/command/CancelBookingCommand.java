package edu.najah.command;

import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;
import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.service.BookingService;

public class CancelBookingCommand implements BookingCommand {

    private final BookingService bookingService;
    private final String bookingId;
    private final boolean refundPaid;
    private BookingStatus previousStatus;

    public CancelBookingCommand(BookingService bookingService, String bookingId, boolean refundPaid) {
        this.bookingService = bookingService;
        this.bookingId = bookingId;
        this.refundPaid = refundPaid;
    }

    @Override
    public void execute() {
        Booking booking = bookingService.getBooking(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));
        this.previousStatus = booking.getStatus();
        bookingService.cancelBooking(bookingId);
    }

    @Override
    public void undo() {
        if (refundPaid) {
            throw new IllegalStateException("Cannot undo cancellation: a refund has already been paid");
        }

        Booking booking = bookingService.getBooking(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        if (booking.getStatus() != BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is not cancelled: " + bookingId);
        }

        Room room = booking.getRoom();
        if (room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new IllegalStateException("Cannot undo cancellation: room " + room.getRoomNumber() + " is under maintenance");
        }

        if (!bookingService.isRoomAvailableForRange(room.getRoomNumber(), booking.getDateRange())) {
            throw new IllegalStateException("Cannot undo cancellation: room " + room.getRoomNumber() + " is no longer available for " + booking.getDateRange());
        }

        if (previousStatus != null) {
            if (previousStatus == BookingStatus.CHECKED_IN) {
                if (!room.isAvailableForBooking()) {
                    throw new IllegalStateException("Room " + room.getRoomNumber() + " is not ready to restore check-in");
                }
                booking.setStatus(previousStatus);
                room.setStatus(RoomStatus.OCCUPIED);
            } else {
                booking.setStatus(previousStatus);
            }
        }
    }

    @Override
    public String getDescription() {
        return "Cancel booking " + bookingId;
    }
}