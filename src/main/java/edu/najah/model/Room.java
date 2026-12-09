package edu.najah.model;

public class Room {

    private final int roomNumber;
    private RoomType type;
    private Money pricePerNight;
    private RoomStatus status;

    public Room(int roomNumber, RoomType type, Money pricePerNight) {
        if (roomNumber <= 0) {
            throw new IllegalArgumentException("Room number must be positive");
        }
        if (type == null) {
            throw new IllegalArgumentException("Room type is required");
        }
        if (pricePerNight == null || pricePerNight.getAmount().doubleValue() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.status = RoomStatus.AVAILABLE;
    }

    public boolean isAvailableForBooking() {
        return this.status == RoomStatus.AVAILABLE;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomType getType() {
        return type;
    }

    public void setType(RoomType type) {
        if (type == null) {
            throw new IllegalArgumentException("Room type is required");
        }
        this.type = type;
    }

    public Money getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(Money pricePerNight) {
        if (pricePerNight == null || pricePerNight.getAmount().doubleValue() <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        this.pricePerNight = pricePerNight;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Room status is required");
        }
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Room other = (Room) o;
        return roomNumber == other.roomNumber;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(roomNumber);
    }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + type + ") - " + status + " - " + pricePerNight;
    }
}