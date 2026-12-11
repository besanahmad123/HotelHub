package edu.najah.model;

import edu.najah.state.BookingState;
import edu.najah.state.CancelledState;
import edu.najah.state.CheckedInState;
import edu.najah.state.CheckedOutState;
import edu.najah.state.ConfirmedState;
import edu.najah.state.NoShowState;
import edu.najah.state.PendingState;

public class Booking {

    private final String id;
    private final Guest guest;
    private final Room room;
    private final DateRange dateRange;
    private final Money totalPrice;
    private BookingState state;

    public Booking(String id, Guest guest, Room room, DateRange dateRange, Money totalPrice) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking ID is required");
        }
        if (guest == null) {
            throw new IllegalArgumentException("Guest is required");
        }
        if (room == null) {
            throw new IllegalArgumentException("Room is required");
        }
        if (dateRange == null) {
            throw new IllegalArgumentException("Date range is required");
        }
        if (totalPrice == null) {
            throw new IllegalArgumentException("Total price is required");
        }
        this.id = id.trim();
        this.guest = guest;
        this.room = room;
        this.dateRange = dateRange;
        this.totalPrice = totalPrice;
        this.state = new PendingState();
    }

    public void setState(BookingState state) {
        if (state == null) {
            throw new IllegalArgumentException("Booking state is required");
        }
        this.state = state;
    }

    public BookingState getState() {
        return state;
    }

    public void setStatus(BookingStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Booking status is required");
        }
        switch (status) {
            case PENDING -> this.state = new PendingState();
            case CONFIRMED -> this.state = new ConfirmedState();
            case CHECKED_IN -> this.state = new CheckedInState();
            case CHECKED_OUT -> this.state = new CheckedOutState();
            case CANCELLED -> this.state = new CancelledState();
            case NO_SHOW -> this.state = new NoShowState();
        }
    }

    public void confirm() {
        this.state.confirm(this);
    }

    public void checkIn() {
        this.state.checkIn(this);
    }

    public void checkOut() {
        this.state.checkOut(this);
    }

    public void cancel() {
        this.state.cancel(this);
    }

    public void markNoShow() {
        this.state.markNoShow(this);
    }

    public boolean isActive() {
        BookingStatus current = getStatus();
        return current == BookingStatus.PENDING
                || current == BookingStatus.CONFIRMED
                || current == BookingStatus.CHECKED_IN;
    }

    public String getId() {
        return id;
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public DateRange getDateRange() {
        return dateRange;
    }

    public Money getTotalPrice() {
        return totalPrice;
    }

    public BookingStatus getStatus() {
        return state.getStatus();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Booking other = (Booking) o;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Booking " + id + ": " + guest.getName() + " -> Room " + room.getRoomNumber() + " (" + dateRange + ") - " + getStatus();
    }
}