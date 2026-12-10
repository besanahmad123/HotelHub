package edu.najah.model;

public class Booking {

    private final String id;
    private final Guest guest;
    private final Room room;
    private final DateRange dateRange;
    private final Money totalPrice;
    private BookingStatus status;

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
        this.status = BookingStatus.PENDING;
    }

    public void setStatus(BookingStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Booking status is required");
        }
        this.status = status;
    }

    public void confirm() {
        if (this.status != BookingStatus.PENDING) {
            throw new IllegalStateException("Only pending bookings can be confirmed");
        }
        this.status = BookingStatus.CONFIRMED;
    }

    public void checkIn() {
        if (this.status != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed bookings can be checked in");
        }
        this.status = BookingStatus.CHECKED_IN;
    }

    public void checkOut() {
        if (this.status != BookingStatus.CHECKED_IN) {
            throw new IllegalStateException("Only checked-in bookings can be checked out");
        }
        this.status = BookingStatus.CHECKED_OUT;
    }

    public void cancel() {
        if (this.status == BookingStatus.CANCELLED || this.status == BookingStatus.CHECKED_OUT) {
            throw new IllegalStateException("Cannot cancel this booking");
        }
        this.status = BookingStatus.CANCELLED;
    }

    public void markNoShow() {
        if (this.status != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed bookings can be marked as no-show");
        }
        this.status = BookingStatus.NO_SHOW;
    }

    public boolean isActive() {
        return this.status == BookingStatus.PENDING
                || this.status == BookingStatus.CONFIRMED
                || this.status == BookingStatus.CHECKED_IN;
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
        return status;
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
        return "Booking " + id + ": " + guest.getName() + " -> Room " + room.getRoomNumber() + " (" + dateRange + ") - " + status;
    }
}