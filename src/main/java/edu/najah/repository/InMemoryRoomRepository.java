package edu.najah.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import edu.najah.model.DateRange;
import edu.najah.model.Room;

public class InMemoryRoomRepository implements RoomRepository {

    private final Map<String, Room> rooms = new HashMap<>();

    @Override
    public Room findByNumber(String roomNumber) {
        return rooms.get(roomNumber);
    }

    @Override
    public List<Room> findAvailable(DateRange dateRange) {
        return new ArrayList<>(rooms.values());
    }

    @Override
    public List<Room> findAll() {
        return new ArrayList<>(rooms.values());
    }

    @Override
    public void save(Room room) {
        rooms.put(String.valueOf(room.getRoomNumber()), room);
    }

    @Override
    public void update(Room room) {
        rooms.put(String.valueOf(room.getRoomNumber()), room);
    }
}