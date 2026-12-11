package edu.najah.repository;

import java.util.List;

import edu.najah.model.Guest;

public interface GuestRepository {

    Guest findById(String guestId);

    List<Guest> findAll();

    void save(Guest guest);

    void update(Guest guest);
}