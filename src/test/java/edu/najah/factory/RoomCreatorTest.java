package edu.najah.factory;

import static org.junit.jupiter.api.Assertions.*;

import edu.najah.model.Money;
import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.model.RoomType;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

public class RoomCreatorTest {

    @Test
    public void testLoadRoomsFromFile() throws FileNotFoundException {
        List<Room> rooms = RoomCreator.loadRooms("rooms.txt");

        assertEquals(8, rooms.size());

        Room room101 = rooms.get(0);
        assertEquals(101, room101.getRoomNumber());
        assertEquals(RoomType.SINGLE, room101.getType());
        assertEquals(new Money(new BigDecimal("50.00")), room101.getPricePerNight());
        assertEquals(RoomStatus.AVAILABLE, room101.getStatus());

        Room room201 = rooms.get(3);
        assertEquals(201, room201.getRoomNumber());
        assertEquals(RoomType.DOUBLE, room201.getType());
        assertEquals(new Money(new BigDecimal("80.00")), room201.getPricePerNight());
        assertEquals(RoomStatus.AVAILABLE, room201.getStatus());

        Room room302 = rooms.get(7);
        assertEquals(302, room302.getRoomNumber());
        assertEquals(RoomType.SUITE, room302.getType());
        assertEquals(new Money(new BigDecimal("150.00")), room302.getPricePerNight());
        assertEquals(RoomStatus.MAINTENANCE, room302.getStatus());
    }

    @Test
    public void testCreateIndividualRooms() {
        Room single = RoomCreator.forType(RoomType.SINGLE).createRoom(105, RoomStatus.AVAILABLE);
        assertEquals(new Money(new BigDecimal("50.00")), single.getPricePerNight());

        Room doubleRoom = RoomCreator.forType(RoomType.DOUBLE).createRoom(205, RoomStatus.AVAILABLE);
        assertEquals(new Money(new BigDecimal("80.00")), doubleRoom.getPricePerNight());

        Room suite = RoomCreator.forType(RoomType.SUITE).createRoom(305, RoomStatus.MAINTENANCE);
        assertEquals(new Money(new BigDecimal("150.00")), suite.getPricePerNight());
        assertEquals(RoomStatus.MAINTENANCE, suite.getStatus());
    }
}