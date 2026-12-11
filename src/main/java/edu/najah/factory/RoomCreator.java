package edu.najah.factory;

import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.model.RoomType;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public abstract class RoomCreator {

    public abstract Room createRoom(RoomType type, int roomNumber, RoomStatus status);

    public List<Room> loadRooms(String filePath) throws FileNotFoundException {
        List<Room> rooms = new ArrayList<>();
        Scanner scanner = new Scanner(new File(filePath));

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split(";");
            RoomType type = RoomType.valueOf(parts[0].trim());
            int roomNumber = Integer.parseInt(parts[1].trim());

            RoomStatus status = RoomStatus.AVAILABLE;
            if (parts.length == 3) {
                status = RoomStatus.valueOf(parts[2].trim());
            }

            Room room = createRoom(type, roomNumber, status);
            rooms.add(room);
        }

        scanner.close();
        return rooms;
    }
}