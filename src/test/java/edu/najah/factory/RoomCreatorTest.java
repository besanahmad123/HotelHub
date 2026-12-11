package edu.najah.factory;

import static org.junit.jupiter.api.Assertions.*;

import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.model.RoomType;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class RoomCreatorTest {

    @Test
    void testLoadRoomsFromFile() throws FileNotFoundException {
        RoomCreator creator = new StandardRoomCreator();
        List<Room> rooms = creator.loadRooms("rooms.txt");

        assertEquals(8, rooms.size());

        Room firstRoom = rooms.get(0);
        assertEquals(101, firstRoom.getRoomNumber());
        assertEquals(RoomType.SINGLE, firstRoom.getType());
        assertEquals(RoomStatus.AVAILABLE, firstRoom.getStatus());
        assertEquals(new BigDecimal("100.00"), firstRoom.getPricePerNight().getAmount());

        Room lastRoom = rooms.get(7);
        assertEquals(302, lastRoom.getRoomNumber());
        assertEquals(RoomType.SUITE, lastRoom.getType());
        assertEquals(RoomStatus.MAINTENANCE, lastRoom.getStatus());
        assertEquals(new BigDecimal("250.00"), lastRoom.getPricePerNight().getAmount());
    }
}