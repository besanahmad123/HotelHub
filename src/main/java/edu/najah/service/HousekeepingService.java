package edu.najah.service;

import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.repository.RoomRepository;
import java.util.List;

public class HousekeepingService {

    private final RoomRepository roomRepository;

    public HousekeepingService(RoomRepository roomRepository) {
        if (roomRepository == null) {
            throw new IllegalArgumentException("Room repository is required");
        }
        this.roomRepository = roomRepository;
    }

    public void markRoomDirty(int roomNumber) {
        Room room = getRoomOrThrow(roomNumber);
        if (room.getStatus() == RoomStatus.OCCUPIED) {
            throw new IllegalStateException("Cannot mark an occupied room as dirty before checkout");
        }
        room.setStatus(RoomStatus.DIRTY);
        roomRepository.save(room);
    }

    public void cleanRoom(int roomNumber) {
        Room room = getRoomOrThrow(roomNumber);
        if (room.getStatus() == RoomStatus.OCCUPIED) {
            throw new IllegalStateException("Cannot clean an occupied room");
        }
        if (room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new IllegalStateException("Room is under maintenance; complete maintenance first");
        }
        room.setStatus(RoomStatus.AVAILABLE);
        roomRepository.save(room);
    }

    public void putUnderMaintenance(int roomNumber) {
        Room room = getRoomOrThrow(roomNumber);
        if (room.getStatus() == RoomStatus.OCCUPIED) {
            throw new IllegalStateException("Cannot put an occupied room under maintenance");
        }
        room.setStatus(RoomStatus.MAINTENANCE);
        roomRepository.save(room);
    }

    public void completeMaintenance(int roomNumber) {
        Room room = getRoomOrThrow(roomNumber);
        if (room.getStatus() != RoomStatus.MAINTENANCE) {
            throw new IllegalStateException("Room is not under maintenance");
        }
        room.setStatus(RoomStatus.AVAILABLE);
        roomRepository.save(room);
    }

    public List<Room> getDirtyRooms() {
        return roomRepository.findByStatus(RoomStatus.DIRTY);
    }

    public List<Room> getRoomsByStatus(RoomStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Room status is required");
        }
        return roomRepository.findByStatus(status);
    }

    private Room getRoomOrThrow(int roomNumber) {
        return roomRepository.findByRoomNumber(roomNumber)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomNumber));
    }
}