package edu.najah.factory;

import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.model.RoomType;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public abstract class RoomCreator {

    public abstract Room createRoom(int roomNumber, RoomStatus status);

    public static RoomCreator forType(RoomType type) {
        if (type == null) {
            throw new IllegalArgumentException("Room type cannot be null");
        }
        Map<RoomType, RoomCreator> creators = new EnumMap<>(RoomType.class);
        creators.put(RoomType.SINGLE, new SingleRoomCreator());
        creators.put(RoomType.DOUBLE, new DoubleRoomCreator());
        creators.put(RoomType.SUITE, new SuiteRoomCreator());

        RoomCreator creator = creators.get(type);
        if (creator == null) {
            throw new IllegalArgumentException("Unsupported room type: " + type);
        }
        return creator;
    }

    public static List<Room> loadRooms(String filePath) throws FileNotFoundException {
        List<Room> rooms = new ArrayList<>();

        try (Scanner scanner = new Scanner(new File(filePath))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split(";");
                if (parts.length != 2 && parts.length != 3) {
                    throw new IllegalArgumentException("Invalid room format in line: " + line);
                }

                RoomType type = RoomType.valueOf(parts[0].trim());
                int roomNumber = Integer.parseInt(parts[1].trim());

                RoomStatus status = RoomStatus.AVAILABLE;
                if (parts.length == 3) {
                    status = RoomStatus.valueOf(parts[2].trim());
                }

                RoomCreator creator = RoomCreator.forType(type);
                rooms.add(creator.createRoom(roomNumber, status));
            }
        }

        return rooms;
    }
}