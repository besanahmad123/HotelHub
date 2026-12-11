package edu.najah.command;

import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;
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

        if (previousStatus != null) {
            booking.setStatus(previousStatus);
        }
    }

    @Override
    public String getDescription() {
        return "Cancel booking " + bookingId;
    }
}