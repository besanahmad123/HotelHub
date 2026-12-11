package edu.najah.factory;

import edu.najah.model.Money;
import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.model.RoomType;
import java.math.BigDecimal;

public class StandardRoomCreator extends RoomCreator {

    @Override
    public Room createRoom(RoomType type, int roomNumber, RoomStatus status) {
        if (type == null) {
            throw new IllegalArgumentException("Room type cannot be null");
        }

        Money price;

        if (type == RoomType.SINGLE) {
            price = new Money(new BigDecimal("100.00"));
        } else if (type == RoomType.DOUBLE) {
            price = new Money(new BigDecimal("150.00"));
        } else if (type == RoomType.SUITE) {
            price = new Money(new BigDecimal("250.00"));
        } else {
            throw new IllegalArgumentException("Unsupported room type: " + type);
        }

        Room room = new Room(roomNumber, type, price);

        if (status != RoomStatus.AVAILABLE) {
            room.setStatus(status);
        }

        return room;
    }
}