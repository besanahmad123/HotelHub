package edu.najah.repository;

import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    void save(Room room);
    Optional<Room> findByRoomNumber(int roomNumber);
    List<Room> findAll();
    List<Room> findByStatus(RoomStatus status);
}