package edu.najah.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import edu.najah.model.Guest;

public class InMemoryGuestRepository implements GuestRepository {

    private final Map<String, Guest> guests = new HashMap<>();

    @Override
    public Guest findById(String guestId) {
        return guests.get(guestId);
    }

    @Override
    public List<Guest> findAll() {
        return new ArrayList<>(guests.values());
    }

    @Override
    public void save(Guest guest) {
        guests.put(guest.getId(), guest);
    }

    @Override
    public void update(Guest guest) {
        guests.put(guest.getId(), guest);
    }
}