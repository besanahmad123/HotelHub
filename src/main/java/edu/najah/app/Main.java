package edu.najah.app;

import edu.najah.model.Booking;
import edu.najah.model.DateRange;
import edu.najah.model.Email;
import edu.najah.model.Guest;
import edu.najah.model.MembershipLevel;
import edu.najah.model.Money;
import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.model.RoomType;
import edu.najah.notification.BookingSubject;
import edu.najah.pricing.ExtraType;
import edu.najah.pricing.PricingService;
import edu.najah.pricing.RamadanOfferPolicy;
import edu.najah.pricing.StandardPricingPolicy;
import edu.najah.repository.BookingRepository;
import edu.najah.repository.RoomRepository;
import edu.najah.service.BookingService;
import edu.najah.service.HousekeepingService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        RoomRepository roomRepository = new TempRoomRepository();
        BookingRepository bookingRepository = new TempBookingRepository();
        BookingSubject bookingSubject = (booking, message) ->
                System.out.println("[Notification] " + booking.getId() + ": " + message);

        PricingService pricingService = new PricingService(new StandardPricingPolicy());
        HousekeepingService housekeepingService = new HousekeepingService(roomRepository);
        BookingService bookingService = new BookingService(
                roomRepository,
                bookingRepository,
                pricingService,
                housekeepingService,
                bookingSubject
        );

        seedInitialRooms(roomRepository);

        boolean running = true;
        while (running) {
            printMenu(pricingService.getActivePolicy().getName());
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> viewAllRooms(roomRepository);
                    case "2" -> checkAvailableRooms(bookingService);
                    case "3" -> createBookingFlow(bookingService);
                    case "4" -> manageBookingStatus(bookingService, "CONFIRM");
                    case "5" -> manageBookingStatus(bookingService, "CHECK_IN");
                    case "6" -> manageBookingStatus(bookingService, "CHECK_OUT");
                    case "7" -> manageBookingStatus(bookingService, "CANCEL");
                    case "8" -> viewAllBookings(bookingService);
                    case "9" -> housekeepingMenu(housekeepingService);
                    case "10" -> switchPricingPolicy(pricingService);
                    case "0" -> {
                        running = false;
                        System.out.println("Exiting HotelHub System. Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Please choose a number from the menu.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void seedInitialRooms(RoomRepository roomRepository) {
        RoomType[] types = RoomType.values();
        RoomType standard = types[0];
        RoomType secondType = types.length > 1 ? types[1] : types[0];

        roomRepository.save(new Room(101, standard, new Money(new BigDecimal("100"))));
        roomRepository.save(new Room(102, secondType, new Money(new BigDecimal("150"))));
        roomRepository.save(new Room(201, RoomType.SUITE, new Money(new BigDecimal("250"))));
    }

    private static void printMenu(String currentPolicy) {
        System.out.println("\n==========================================");
        System.out.println("   HotelHub Management System");
        System.out.println("   Active Policy: " + currentPolicy);
        System.out.println("==========================================");
        System.out.println("1.  View All Rooms");
        System.out.println("2.  Check Available Rooms by Date");
        System.out.println("3.  Create New Booking");
        System.out.println("4.  Confirm Booking");
        System.out.println("5.  Check-In Guest");
        System.out.println("6.  Check-Out Guest");
        System.out.println("7.  Cancel Booking");
        System.out.println("8.  View All Bookings");
        System.out.println("9.  Housekeeping & Maintenance");
        System.out.println("10. Switch Pricing Policy");
        System.out.println("0.  Exit");
        System.out.print("Enter your choice: ");
    }

    private static void viewAllRooms(RoomRepository roomRepository) {
        List<Room> rooms = roomRepository.findAll();
        if (rooms.isEmpty()) {
            System.out.println("No rooms found.");
            return;
        }
        System.out.println("\n--- All Rooms ---");
        for (Room room : rooms) {
            System.out.println(room);
        }
    }

    private static void checkAvailableRooms(BookingService bookingService) {
        DateRange range = readDateRange();
        List<Room> available = bookingService.getAvailableRooms(range);
        if (available.isEmpty()) {
            System.out.println("No rooms available for " + range);
            return;
        }
        System.out.println("\n--- Available Rooms (" + range + ") ---");
        for (Room room : available) {
            System.out.println(room);
        }
    }

    private static void createBookingFlow(BookingService bookingService) {
        System.out.print("Enter Booking ID (e.g. B-101): ");
        String bookingId = scanner.nextLine().trim();

        System.out.print("Enter Guest ID (e.g. G-1): ");
        String guestId = scanner.nextLine().trim();

        System.out.print("Enter Guest Name: ");
        String guestName = scanner.nextLine().trim();

        System.out.print("Enter Guest Email: ");
        Email email = new Email(scanner.nextLine().trim());

        System.out.print("Enter Membership Level (REGULAR / SILVER / GOLD): ");
        MembershipLevel level = MembershipLevel.valueOf(scanner.nextLine().trim().toUpperCase());

        Guest guest = new Guest(guestId, guestName, email, level);

        int roomNumber = readInt("Enter Room Number (101, 102, 201): ");
        DateRange dateRange = readDateRange();
        List<ExtraType> extras = readExtras();

        Booking booking = bookingService.createBooking(bookingId, guest, roomNumber, dateRange, extras);
        System.out.println("Booking Created Successfully!");
        System.out.println(booking + " | Total Price (incl. VAT): " + booking.getTotalPrice());
    }

    private static void manageBookingStatus(BookingService bookingService, String action) {
        System.out.print("Enter Booking ID: ");
        String bookingId = scanner.nextLine().trim();

        switch (action) {
            case "CONFIRM" -> {
                bookingService.confirmBooking(bookingId);
                System.out.println("Booking " + bookingId + " confirmed.");
            }
            case "CHECK_IN" -> {
                bookingService.checkIn(bookingId);
                System.out.println("Guest checked in for booking " + bookingId + ".");
            }
            case "CHECK_OUT" -> {
                bookingService.checkOut(bookingId);
                System.out.println("Guest checked out for booking " + bookingId + ". Room is now DIRTY.");
            }
            case "CANCEL" -> {
                bookingService.cancelBooking(bookingId);
                System.out.println("Booking " + bookingId + " cancelled.");
            }
        }
    }

    private static void viewAllBookings(BookingService bookingService) {
        List<Booking> bookings = bookingService.getAllBookings();
        if (bookings.isEmpty()) {
            System.out.println("No bookings recorded yet.");
            return;
        }
        System.out.println("\n--- All Bookings ---");
        for (Booking b : bookings) {
            System.out.println(b + " | Total: " + b.getTotalPrice());
        }
    }

    private static void housekeepingMenu(HousekeepingService housekeepingService) {
        System.out.println("\n--- Housekeeping & Maintenance ---");
        System.out.println("1. Clean a Room");
        System.out.println("2. Put Room Under Maintenance");
        System.out.println("3. Complete Room Maintenance");
        System.out.println("4. View Dirty Rooms");
        System.out.print("Choose action: ");
        String subChoice = scanner.nextLine().trim();

        switch (subChoice) {
            case "1" -> {
                int roomNum = readInt("Enter Room Number to clean: ");
                housekeepingService.cleanRoom(roomNum);
                System.out.println("Room " + roomNum + " is now CLEAN and AVAILABLE.");
            }
            case "2" -> {
                int roomNum = readInt("Enter Room Number for maintenance: ");
                housekeepingService.putUnderMaintenance(roomNum);
                System.out.println("Room " + roomNum + " is now under MAINTENANCE.");
            }
            case "3" -> {
                int roomNum = readInt("Enter Room Number to finish maintenance: ");
                housekeepingService.completeMaintenance(roomNum);
                System.out.println("Room " + roomNum + " maintenance completed and is now AVAILABLE.");
            }
            case "4" -> {
                List<Room> dirtyRooms = housekeepingService.getDirtyRooms();
                if (dirtyRooms.isEmpty()) {
                    System.out.println("No dirty rooms right now.");
                } else {
                    for (Room r : dirtyRooms) {
                        System.out.println(r);
                    }
                }
            }
            default -> System.out.println("Invalid housekeeping option.");
        }
    }

    private static void switchPricingPolicy(PricingService pricingService) {
        System.out.println("\n--- Select Pricing Policy ---");
        System.out.println("1. Standard Pricing Policy (Summer +20%, >=7 nights -10%, Membership Discount)");
        System.out.println("2. Ramadan Offer Policy (15% Off)");
        System.out.print("Choose policy: ");
        String policyChoice = scanner.nextLine().trim();

        if ("1".equals(policyChoice)) {
            pricingService.setPricingPolicy(new StandardPricingPolicy());
            System.out.println("Switched to Standard Pricing Policy.");
        } else if ("2".equals(policyChoice)) {
            pricingService.setPricingPolicy(new RamadanOfferPolicy());
            System.out.println("Switched to Ramadan Offer Policy.");
        } else {
            System.out.println("Invalid policy choice.");
        }
    }

    private static DateRange readDateRange() {
        LocalDate checkIn = readDate("Enter Check-In Date (YYYY-MM-DD): ");
        LocalDate checkOut = readDate("Enter Check-Out Date (YYYY-MM-DD): ");
        return new DateRange(checkIn, checkOut);
    }

    private static LocalDate readDate(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return LocalDate.parse(input);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Please use YYYY-MM-DD (e.g. 2026-07-15).");
        }
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number: " + input);
        }
    }

    private static List<ExtraType> readExtras() {
        List<ExtraType> extras = new ArrayList<>();
        System.out.print("Add Extra Bed ($45)? (y/n): ");
        if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
            extras.add(ExtraType.EXTRA_BED);
        }
        System.out.print("Add Airport Pickup ($20)? (y/n): ");
        if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
            extras.add(ExtraType.AIRPORT_PICKUP);
        }
        System.out.print("Add Late Checkout ($25)? (y/n): ");
        if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
            extras.add(ExtraType.LATE_CHECKOUT);
        }
        return extras;
    }

    private static class TempRoomRepository implements RoomRepository {
        private final Map<Integer, Room> storage = new HashMap<>();

        @Override
        public void save(Room room) {
            storage.put(room.getRoomNumber(), room);
        }

        @Override
        public Optional<Room> findByRoomNumber(int roomNumber) {
            return Optional.ofNullable(storage.get(roomNumber));
        }

        @Override
        public List<Room> findAll() {
            return new ArrayList<>(storage.values());
        }

        @Override
        public List<Room> findByStatus(RoomStatus status) {
            List<Room> result = new ArrayList<>();
            for (Room room : storage.values()) {
                if (room.getStatus() == status) {
                    result.add(room);
                }
            }
            return result;
        }
    }

    private static class TempBookingRepository implements BookingRepository {
        private final Map<String, Booking> storage = new LinkedHashMap<>();

        @Override
        public void save(Booking booking) {
            storage.put(booking.getId(), booking);
        }

        @Override
        public Optional<Booking> findById(String id) {
            return Optional.ofNullable(storage.get(id));
        }

        @Override
        public List<Booking> findAll() {
            return new ArrayList<>(storage.values());
        }

        @Override
        public List<Booking> findByRoomNumber(int roomNumber) {
            List<Booking> result = new ArrayList<>();
            for (Booking booking : storage.values()) {
                if (booking.getRoom().getRoomNumber() == roomNumber) {
                    result.add(booking);
                }
            }
            return result;
        }
    }
}