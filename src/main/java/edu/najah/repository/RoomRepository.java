package edu.najah.repository;

import java.util.List;

import edu.najah.model.DateRange;
import edu.najah.model.Room;

public interface RoomRepository {

    Room findByNumber(String roomNumber);

    List<Room> findAvailable(DateRange dateRange);

    List<Room> findAll();

    void save(Room room);

    void update(Room room);
}