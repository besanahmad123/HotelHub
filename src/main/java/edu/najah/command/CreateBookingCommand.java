package edu.najah.command;

import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;
import edu.najah.model.DateRange;
import edu.najah.model.Guest;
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
            existing.get().setStatus(BookingStatus.PENDING);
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