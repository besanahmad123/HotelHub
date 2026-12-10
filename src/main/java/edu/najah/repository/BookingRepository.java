package edu.najah.repository;

import java.util.List;

import edu.najah.model.Booking;

public interface BookingRepository {

    Booking findById(String bookingId);

    List<Booking> findAll();

    void save(Booking booking);

    void update(Booking booking);
}