package edu.najah.factory;

import edu.najah.model.Money;
import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.model.RoomType;
import java.math.BigDecimal;

public class SingleRoomCreator extends RoomCreator {

    @Override
    public Room createRoom(int roomNumber, RoomStatus status) {
        Room room = new Room(roomNumber, RoomType.SINGLE, new Money(new BigDecimal("50.00")));
        if (status != RoomStatus.AVAILABLE) {
            room.setStatus(status);
        }
        return room;
    }
}