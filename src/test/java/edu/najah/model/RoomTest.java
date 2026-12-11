package edu.najah.model;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

public class RoomTest {

    @Test
    public void testNewRoomIsAvailableByDefault() {
        Room room = new Room(105, RoomType.SINGLE, new Money(new BigDecimal("50.00")));
        assertEquals(RoomStatus.AVAILABLE, room.getStatus());
        assertTrue(room.isAvailableForBooking());
    }

    @Test
    public void testRoomNotAvailableWhenDirtyOrMaintenance() {
        Room room = new Room(105, RoomType.SINGLE, new Money(new BigDecimal("50.00")));

        room.setStatus(RoomStatus.DIRTY);
        assertFalse(room.isAvailableForBooking());

        room.setStatus(RoomStatus.MAINTENANCE);
        assertFalse(room.isAvailableForBooking());
    }

    @Test
    public void testInvalidRoomNumberThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Room(0, RoomType.DOUBLE, new Money(new BigDecimal("80.00")));
        });
    }

    @Test
    public void testZeroPriceThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Room(102, RoomType.SUITE, new Money(BigDecimal.ZERO));
        });
    }
}