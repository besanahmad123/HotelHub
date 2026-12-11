package edu.najah.builder;

import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;
import edu.najah.model.DateRange;
import edu.najah.model.Guest;
import edu.najah.model.Money;
import edu.najah.model.Room;
import edu.najah.pricing.ExtraType;
import edu.najah.pricing.PricingService;
import java.util.ArrayList;
import java.util.List;

public class BookingBuilder {

    private String id;
    private Guest guest;
    private Room room;
    private DateRange dateRange;
    private Money totalPrice;
    private List<ExtraType> extras = new ArrayList<>();
    private PricingService pricingService;
    private BookingStatus initialStatus;

    public BookingBuilder id(String id) {
        this.id = id;
        return this;
    }

    public BookingBuilder guest(Guest guest) {
        this.guest = guest;
        return this;
    }

    public BookingBuilder room(Room room) {
        this.room = room;
        return this;
    }

    public BookingBuilder dateRange(DateRange dateRange) {
        this.dateRange = dateRange;
        return this;
    }

    public BookingBuilder totalPrice(Money totalPrice) {
        this.totalPrice = totalPrice;
        return this;
    }

    public BookingBuilder extras(List<ExtraType> extras) {
        if (extras != null) {
            this.extras = new ArrayList<>(extras);
        }
        return this;
    }

    public BookingBuilder pricingService(PricingService pricingService) {
        this.pricingService = pricingService;
        return this;
    }

    public BookingBuilder status(BookingStatus status) {
        this.initialStatus = status;
        return this;
    }

    public Booking build() {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalStateException("Booking ID is required");
        }
        if (guest == null) {
            throw new IllegalStateException("Guest is required");
        }
        if (room == null) {
            throw new IllegalStateException("Room is required");
        }
        if (dateRange == null) {
            throw new IllegalStateException("Date range is required");
        }

        Money resolvedPrice = totalPrice;
        if (resolvedPrice == null && pricingService != null) {
            resolvedPrice = pricingService.calculateTotalPrice(room, guest, dateRange, extras);
        }
        if (resolvedPrice == null) {
            throw new IllegalStateException("Total price or PricingService is required");
        }

        Booking booking = new Booking(id.trim(), guest, room, dateRange, resolvedPrice);
        if (initialStatus != null && initialStatus != BookingStatus.PENDING) {
            booking.setStatus(initialStatus);
        }
        return booking;
    }
}