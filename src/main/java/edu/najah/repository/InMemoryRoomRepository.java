package edu.najah.repository;

import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRoomRepository implements RoomRepository {
    private final Map<Integer, Room> rooms = new LinkedHashMap<>();

    @Override
    public void save(Room room) {
        rooms.put(room.getRoomNumber(), room);
    }

    @Override
    public Optional<Room> findByRoomNumber(int roomNumber) {
        return Optional.ofNullable(rooms.get(roomNumber));
    }

    @Override
    public List<Room> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(rooms.values()));
    }

    @Override
    public List<Room> findByStatus(RoomStatus status) {
        List<Room> result = new ArrayList<>();
        for (Room room : rooms.values()) {
            if (room.getStatus() == status) {
                result.add(room);
            }
        }
        return Collections.unmodifiableList(result);
    }
}