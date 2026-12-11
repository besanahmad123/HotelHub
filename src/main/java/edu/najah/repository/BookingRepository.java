package edu.najah.repository;

import edu.najah.model.Booking;
import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    void save(Booking booking);
    Optional<Booking> findById(String id);
    List<Booking> findAll();
    List<Booking> findByRoomNumber(int roomNumber);
}