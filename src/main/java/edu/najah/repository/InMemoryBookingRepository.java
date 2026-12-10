package edu.najah.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import edu.najah.model.Booking;

public class InMemoryBookingRepository implements BookingRepository {

    private final Map<String, Booking> bookings = new HashMap<>();

    @Override
    public Booking findById(String bookingId) {
        return bookings.get(bookingId);
    }

    @Override
    public List<Booking> findAll() {
        return new ArrayList<>(bookings.values());
    }

    @Override
    public void save(Booking booking) {
        bookings.put(booking.getId(), booking);
    }

    @Override
    public void update(Booking booking) {
        bookings.put(booking.getId(), booking);
    }
}