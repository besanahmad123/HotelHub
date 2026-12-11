package edu.najah.app;

import edu.najah.audit.AuditLog;
import edu.najah.command.CancelBookingCommand;
import edu.najah.command.CheckInCommand;
import edu.najah.command.CheckOutCommand;
import edu.najah.command.CommandHistory;
import edu.najah.command.CreateBookingCommand;
import edu.najah.factory.RoomCreator;
import edu.najah.infrastructure.ConsoleEmailSender;
import edu.najah.infrastructure.ConsoleSmsSender;
import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;
import edu.najah.model.DateRange;
import edu.najah.model.Email;
import edu.najah.model.Guest;
import edu.najah.model.MembershipLevel;
import edu.najah.model.Money;
import edu.najah.model.Room;
import edu.najah.model.RoomType;
import edu.najah.notification.AuditLogObserver;
import edu.najah.notification.BookingSubject;
import edu.najah.notification.EmailNotification;
import edu.najah.notification.SMSNotification;
import edu.najah.pricing.ExtraType;
import edu.najah.pricing.PricingService;
import edu.najah.pricing.RamadanOfferPolicy;
import edu.najah.pricing.StandardPricingPolicy;
import edu.najah.repository.BookingRepository;
import edu.najah.repository.InMemoryBookingRepository;
import edu.najah.repository.InMemoryRoomRepository;
import edu.najah.repository.RoomRepository;
import edu.najah.service.BookingService;
import edu.najah.service.HousekeepingService;

import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final String DEFAULT_ROOMS_FILE = "rooms.txt";
    private static int acceptanceRunCounter = 0;

    public static void main(String[] args) {
        RoomRepository roomRepository = new InMemoryRoomRepository();
        BookingRepository bookingRepository = new InMemoryBookingRepository();

        AuditLog auditLog = new AuditLog();
        CommandHistory commandHistory = new CommandHistory(auditLog);

        BookingSubject bookingSubject = new BookingSubject();
        bookingSubject.attach(new EmailNotification(new ConsoleEmailSender()));
        bookingSubject.attach(new SMSNotification(new ConsoleSmsSender()));
        bookingSubject.attach(new AuditLogObserver(auditLog));

        PricingService pricingService =
                new PricingService(new StandardPricingPolicy());

        HousekeepingService housekeepingService =
                new HousekeepingService(roomRepository);

        BookingService bookingService = new BookingService(
                roomRepository,
                bookingRepository,
                pricingService,
                housekeepingService,
                bookingSubject,
                Clock.systemDefaultZone()
        );

        loadRoomsFromFileOrSeed(roomRepository, DEFAULT_ROOMS_FILE);

        boolean running = true;

        while (running) {
            printRoleMenu(pricingService.getActivePolicy().getName());
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" ->
                            guestMenu(roomRepository, bookingService,
                                    housekeepingService, commandHistory);

                    case "2" ->
                            receptionistMenu(roomRepository, bookingService,
                                    housekeepingService, commandHistory);

                    case "3" ->
                            managerMenu(roomRepository, bookingService, pricingService);

                    case "4" ->
                            runAcceptanceScenarios(
                                    bookingService, housekeepingService, auditLog
                            );

                    case "5" ->
                            classicMenu(roomRepository, bookingService,
                                    housekeepingService, pricingService, commandHistory);

                    case "0" -> {
                        running = false;
                        System.out.println("Exiting HotelHub System. Goodbye!");
                    }

                    default ->
                            System.out.println("Invalid option. Please choose a number from the menu.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void loadRoomsFromFileOrSeed(
            RoomRepository roomRepository,
            String filePath
    ) {
        try {
            List<Room> loadedRooms = RoomCreator.loadRooms(filePath);

            if (!loadedRooms.isEmpty()) {
                int added = saveNonDuplicateRooms(roomRepository, loadedRooms);
                System.out.println("Loaded " + added + " rooms from " + filePath + ".");
                return;
            }

        } catch (FileNotFoundException e) {
            System.out.println(
                    "Rooms file not found (" + filePath + "). Seeding default rooms..."
            );

        } catch (Exception e) {
            System.out.println(
                    "Failed to load rooms from file: " + e.getMessage()
                            + ". Seeding default rooms..."
            );
        }

        seedInitialRooms(roomRepository);
    }

    private static int saveNonDuplicateRooms(
            RoomRepository roomRepository,
            List<Room> roomsToLoad
    ) {
        Set<Integer> existingRoomNumbers = new HashSet<>();

        for (Room existing : roomRepository.findAll()) {
            existingRoomNumbers.add(existing.getRoomNumber());
        }

        int added = 0;

        for (Room room : roomsToLoad) {
            if (existingRoomNumbers.add(room.getRoomNumber())) {
                roomRepository.save(room);
                added++;
            }
        }

        return added;
    }

    private static void seedInitialRooms(RoomRepository roomRepository) {
        RoomType[] types = RoomType.values();

        RoomType standard = types[0];
        RoomType secondType = types.length > 1 ? types[1] : types[0];

        roomRepository.save(
                new Room(101, standard, new Money(new BigDecimal("50")))
        );

        roomRepository.save(
                new Room(102, secondType, new Money(new BigDecimal("80")))
        );

        roomRepository.save(
                new Room(201, RoomType.SUITE, new Money(new BigDecimal("150")))
        );
    }

    private static void printRoleMenu(String currentPolicy) {
        System.out.println("\n==========================================");
        System.out.println("   HotelHub Management System");
        System.out.println("   Active Policy: " + currentPolicy);
        System.out.println("==========================================");
        System.out.println("1.  Guest Menu");
        System.out.println("2.  Receptionist / Staff Menu");
        System.out.println("3.  Manager / Admin Menu");
        System.out.println("4.  Run acceptance scenarios");
        System.out.println("5.  Classic Full Menu");
        System.out.println("0.  Exit");
        System.out.print("Enter your choice: ");
    }

    private static void guestMenu(
            RoomRepository roomRepository,
            BookingService bookingService,
            HousekeepingService housekeepingService,
            CommandHistory commandHistory
    ) {
        boolean back = false;

        while (!back) {
            System.out.println("\n--- Guest Menu ---");
            System.out.println("1. View All Rooms");
            System.out.println("2. Check Available Rooms by Date");
            System.out.println("3. Create New Booking");
            System.out.println("4. Confirm Booking");
            System.out.println("5. Cancel Booking");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> viewAllRooms(roomRepository);
                    case "2" -> checkAvailableRooms(bookingService);
                    case "3" -> createBookingFlow(bookingService, commandHistory);

                    case "4" ->
                            manageBookingStatus(
                                    bookingService, housekeepingService,
                                    commandHistory, "CONFIRM"
                            );

                    case "5" ->
                            manageBookingStatus(
                                    bookingService, housekeepingService,
                                    commandHistory, "CANCEL"
                            );

                    case "0" -> back = true;

                    default ->
                            System.out.println("Invalid option. Please choose a number from the menu.");
                }

            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private static void receptionistMenu(
            RoomRepository roomRepository,
            BookingService bookingService,
            HousekeepingService housekeepingService,
            CommandHistory commandHistory
    ) {
        boolean back = false;

        while (!back) {
            System.out.println("\n--- Receptionist / Staff Menu ---");
            System.out.println("1. View All Rooms");
            System.out.println("2. Check Available Rooms by Date");
            System.out.println("3. Check-In Guest");
            System.out.println("4. Check-Out Guest");
            System.out.println("5. View All Bookings");
            System.out.println("6. Housekeeping & Maintenance");
            System.out.println("7. Undo Last Action");
            System.out.println("8. Redo Last Action");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> viewAllRooms(roomRepository);
                    case "2" -> checkAvailableRooms(bookingService);

                    case "3" ->
                            manageBookingStatus(
                                    bookingService, housekeepingService,
                                    commandHistory, "CHECK_IN"
                            );

                    case "4" ->
                            manageBookingStatus(
                                    bookingService, housekeepingService,
                                    commandHistory, "CHECK_OUT"
                            );

                    case "5" -> viewAllBookings(bookingService);
                    case "6" -> housekeepingMenu(housekeepingService);
                    case "7" -> handleUndo(commandHistory);
                    case "8" -> handleRedo(commandHistory);
                    case "0" -> back = true;

                    default ->
                            System.out.println("Invalid option. Please choose a number from the menu.");
                }

            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private static void managerMenu(
            RoomRepository roomRepository,
            BookingService bookingService,
            PricingService pricingService
    ) {
        boolean back = false;

        while (!back) {
            System.out.println("\n--- Manager / Admin Menu ---");
            System.out.println("1. Load Rooms from File (rooms.txt)");
            System.out.println("2. View All Rooms");
            System.out.println("3. View All Bookings");
            System.out.println("4. Switch Pricing Policy");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print(
                                "Enter file path (default: " + DEFAULT_ROOMS_FILE + "): "
                        );

                        String path = scanner.nextLine().trim();

                        if (path.isEmpty()) {
                            path = DEFAULT_ROOMS_FILE;
                        }

                        List<Room> rooms = RoomCreator.loadRooms(path);
                        int added = saveNonDuplicateRooms(roomRepository, rooms);
                        int skipped = rooms.size() - added;

                        System.out.println(
                                "Loaded " + added + " new rooms from " + path
                                        + " (skipped " + skipped
                                        + " already existing rooms)."
                        );
                    }

                    case "2" -> viewAllRooms(roomRepository);
                    case "3" -> viewAllBookings(bookingService);
                    case "4" -> switchPricingPolicy(pricingService);
                    case "0" -> back = true;

                    default ->
                            System.out.println("Invalid option. Please choose a number from the menu.");
                }

            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private static void classicMenu(
            RoomRepository roomRepository,
            BookingService bookingService,
            HousekeepingService housekeepingService,
            PricingService pricingService,
            CommandHistory commandHistory
    ) {
        boolean back = false;

        while (!back) {
            printMenu(pricingService.getActivePolicy().getName());
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> viewAllRooms(roomRepository);
                    case "2" -> checkAvailableRooms(bookingService);
                    case "3" -> createBookingFlow(bookingService, commandHistory);

                    case "4" ->
                            manageBookingStatus(
                                    bookingService, housekeepingService,
                                    commandHistory, "CONFIRM"
                            );

                    case "5" ->
                            manageBookingStatus(
                                    bookingService, housekeepingService,
                                    commandHistory, "CHECK_IN"
                            );

                    case "6" ->
                            manageBookingStatus(
                                    bookingService, housekeepingService,
                                    commandHistory, "CHECK_OUT"
                            );

                    case "7" ->
                            manageBookingStatus(
                                    bookingService, housekeepingService,
                                    commandHistory, "CANCEL"
                            );

                    case "8" -> viewAllBookings(bookingService);
                    case "9" -> housekeepingMenu(housekeepingService);
                    case "10" -> switchPricingPolicy(pricingService);
                    case "11" -> handleUndo(commandHistory);
                    case "12" -> handleRedo(commandHistory);
                    case "0" -> back = true;

                    default ->
                            System.out.println("Invalid option. Please choose a number from the menu.");
                }

            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private static void runAcceptanceScenarios(
            BookingService bookingService,
            HousekeepingService housekeepingService,
            AuditLog auditLog
    ) {
        System.out.println("\n==========================================");
        System.out.println("   Running Acceptance Scenarios");
        System.out.println("==========================================");

        int passed = 0;
        int total = 3;

        LocalDate baseDate = LocalDate.now().plusDays(
                30L + (acceptanceRunCounter * 15L)
        );

        acceptanceRunCounter++;

        // Scenario 1: Full booking lifecycle
        Booking booking1 = null;
        int roomNumber1 = -1;

        try {
            DateRange range1 = new DateRange(
                    baseDate, baseDate.plusDays(3)
            );

            roomNumber1 = findFirstAvailableRoomNumber(
                    bookingService, range1
            );

            String demoId = "ACC-" + System.currentTimeMillis();

            Guest guest = new Guest(
                    "G-ACC",
                    "Sama Thaher",
                    new Email("sama@example.com"),
                    MembershipLevel.GOLD
            );

            booking1 = bookingService.createBooking(
                    demoId,
                    guest,
                    roomNumber1,
                    range1,
                    List.of(ExtraType.LATE_CHECKOUT)
            );

            bookingService.confirmBooking(booking1.getId());
            bookingService.checkIn(booking1.getId());
            bookingService.checkOut(booking1.getId());

            System.out.println(
                    "[PASS] Scenario 1: Full booking lifecycle "
                            + "(Create -> Confirm -> Check-In -> Check-Out -> Clean)"
            );

            passed++;

        } catch (Exception e) {
            System.out.println("[FAIL] Scenario 1: " + e.getMessage());

        } finally {
            cleanupScenarioRoom(
                    bookingService, housekeepingService, booking1, roomNumber1
            );
        }

        // Scenario 2: Reject cancelling a checked-out booking
        Booking booking2 = null;
        int roomNumber2 = -1;

        try {
            DateRange range2 = new DateRange(
                    baseDate.plusDays(4),
                    baseDate.plusDays(6)
            );

            roomNumber2 = findFirstAvailableRoomNumber(
                    bookingService, range2
            );

            String demoId2 = "ACC-CANCEL-" + System.currentTimeMillis();

            Guest guest2 = new Guest(
                    "G-ACC2",
                    "Sama Thaher",
                    new Email("sama@example.com"),
                    MembershipLevel.SILVER
            );

            booking2 = bookingService.createBooking(
                    demoId2, guest2, roomNumber2, range2, List.of()
            );

            bookingService.confirmBooking(booking2.getId());
            bookingService.checkIn(booking2.getId());
            bookingService.checkOut(booking2.getId());

            boolean rejected = false;

            try {
                bookingService.cancelBooking(booking2.getId());
            } catch (Exception ignored) {
                rejected = true;
            }

            if (rejected) {
                System.out.println(
                        "[PASS] Scenario 2: Reject cancelling a checked-out booking"
                );
                passed++;

            } else {
                System.out.println(
                        "[FAIL] Scenario 2: Cancellation after check-out was not rejected"
                );
            }

        } catch (Exception e) {
            System.out.println("[FAIL] Scenario 2: " + e.getMessage());

        } finally {
            cleanupScenarioRoom(
                    bookingService, housekeepingService, booking2, roomNumber2
            );
        }

        // Scenario 3: Command Pattern Undo/Redo with AuditLog verification
        Booking booking3 = null;
        int roomNumber3 = -1;

        try {
            DateRange range3 = new DateRange(
                    baseDate.plusDays(7),
                    baseDate.plusDays(9)
            );

            roomNumber3 = findFirstAvailableRoomNumber(
                    bookingService, range3
            );

            String demoId3 = "ACC-CMD-" + System.currentTimeMillis();

            Guest guest3 = new Guest(
                    "G-ACC3",
                    "Sama Thaher",
                    new Email("sama@example.com"),
                    MembershipLevel.REGULAR
            );

            CommandHistory demoHistory = new CommandHistory(auditLog);

            demoHistory.executeCommand(
                    new CreateBookingCommand(
                            bookingService,
                            demoId3,
                            guest3,
                            roomNumber3,
                            range3,
                            List.of()
                    )
            );

            booking3 = bookingService.getBooking(demoId3)
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Booking not found after creation"
                            )
                    );

            demoHistory.undo();

            BookingStatus afterUndo = bookingService.getBooking(demoId3)
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Booking not found after undo"
                            )
                    )
                    .getStatus();

            demoHistory.redo();

            BookingStatus afterRedo = bookingService.getBooking(demoId3)
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Booking not found after redo"
                            )
                    )
                    .getStatus();

            List<String> entries = auditLog.getEntries();

            boolean hasExecuteLog = entries.contains(
                    "EXECUTE: Create booking " + demoId3
            );

            boolean hasUndoLog = entries.contains(
                    "UNDO: Create booking " + demoId3
            );

            boolean hasRedoLog = entries.contains(
                    "REDO: Create booking " + demoId3
            );

            if (afterUndo == BookingStatus.CANCELLED
                    && afterRedo == BookingStatus.PENDING
                    && hasExecuteLog
                    && hasUndoLog
                    && hasRedoLog) {

                System.out.println(
                        "[PASS] Scenario 3: CommandHistory Execute -> Undo -> Redo "
                                + "& AuditLog entries verified"
                );

                System.out.println("--- Recent AuditLog Entries ---");

                int start = Math.max(0, entries.size() - 5);

                for (int i = start; i < entries.size(); i++) {
                    System.out.println("  * " + entries.get(i));
                }

                passed++;

            } else {
                System.out.println(
                        "[FAIL] Scenario 3: Verification failed (afterUndo="
                                + afterUndo
                                + ", afterRedo=" + afterRedo
                                + ", logs=[exec=" + hasExecuteLog
                                + ", undo=" + hasUndoLog
                                + ", redo=" + hasRedoLog + "])"
                );
            }

        } catch (Exception e) {
            System.out.println("[FAIL] Scenario 3: " + e.getMessage());

        } finally {
            cleanupScenarioRoom(
                    bookingService, housekeepingService, booking3, roomNumber3
            );
        }

        System.out.println("------------------------------------------");
        System.out.println(
                "Acceptance Summary: " + passed + "/" + total + " passed."
        );
    }

    private static void cleanupScenarioRoom(
            BookingService bookingService,
            HousekeepingService housekeepingService,
            Booking booking,
            int roomNumber
    ) {
        if (roomNumber == -1) {
            return;
        }

        try {
            if (booking != null) {
                Booking currentBooking = bookingService
                        .getBooking(booking.getId())
                        .orElse(null);

                if (currentBooking != null) {
                    BookingStatus status = currentBooking.getStatus();

                    if (status == BookingStatus.CHECKED_IN) {
                        bookingService.checkOut(currentBooking.getId());

                    } else if (status == BookingStatus.PENDING
                            || status == BookingStatus.CONFIRMED) {
                        bookingService.cancelBooking(currentBooking.getId());
                    }
                }
            }

        } catch (Exception ignored) {
            // Best-effort booking cleanup.
        }

        try {
            housekeepingService.cleanRoom(roomNumber);

        } catch (Exception ignored) {
            // Best-effort room cleanup.
        }
    }

    private static int findFirstAvailableRoomNumber(
            BookingService bookingService,
            DateRange range
    ) {
        List<Room> available = bookingService.getAvailableRooms(range);

        if (available.isEmpty()) {
            throw new IllegalStateException(
                    "No available rooms for " + range
            );
        }

        return available.get(0).getRoomNumber();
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
        System.out.println("11. Undo Last Action");
        System.out.println("12. Redo Last Action");
        System.out.println("0.  Back");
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

    private static void createBookingFlow(
            BookingService bookingService,
            CommandHistory commandHistory
    ) {
        System.out.print("Enter Booking ID (e.g. B-101): ");
        String bookingId = scanner.nextLine().trim();

        System.out.print("Enter Guest ID (e.g. G-1): ");
        String guestId = scanner.nextLine().trim();

        System.out.print("Enter Guest Name: ");
        String guestName = scanner.nextLine().trim();

        System.out.print("Enter Guest Email: ");
        Email email = new Email(scanner.nextLine().trim());

        System.out.print(
                "Enter Membership Level (REGULAR / SILVER / GOLD): "
        );

        MembershipLevel level = MembershipLevel.valueOf(
                scanner.nextLine().trim().toUpperCase()
        );

        Guest guest = new Guest(guestId, guestName, email, level);

        int roomNumber = readInt("Enter Room Number: ");
        DateRange dateRange = readDateRange();
        List<ExtraType> extras = readExtras();

        commandHistory.executeCommand(
                new CreateBookingCommand(
                        bookingService,
                        bookingId,
                        guest,
                        roomNumber,
                        dateRange,
                        extras
                )
        );

        Booking booking = bookingService.getBooking(bookingId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Booking was not found after creation: " + bookingId
                        )
                );

        System.out.println("Booking Created Successfully!");
        System.out.println(
                booking + " | Total Price (incl. VAT): "
                        + booking.getTotalPrice()
        );
    }

    private static void manageBookingStatus(
            BookingService bookingService,
            HousekeepingService housekeepingService,
            CommandHistory commandHistory,
            String action
    ) {
        System.out.print("Enter Booking ID: ");
        String bookingId = scanner.nextLine().trim();

        switch (action) {
            case "CONFIRM" -> {
                bookingService.confirmBooking(bookingId);
                System.out.println("Booking " + bookingId + " confirmed.");
            }

            case "CHECK_IN" -> {
                commandHistory.executeCommand(
                        new CheckInCommand(bookingService, bookingId)
                );

                System.out.println(
                        "Guest checked in for booking " + bookingId + "."
                );
            }

            case "CHECK_OUT" -> {
                commandHistory.executeCommand(
                        new CheckOutCommand(
                                bookingService,
                                housekeepingService,
                                bookingId
                        )
                );

                System.out.println(
                        "Guest checked out for booking " + bookingId
                                + ". Room is now DIRTY."
                );
            }

            case "CANCEL" -> {
                System.out.print(
                        "Has a refund already been paid? (y/n): "
                );

                boolean refundPaid = "y".equalsIgnoreCase(
                        scanner.nextLine().trim()
                );

                commandHistory.executeCommand(
                        new CancelBookingCommand(
                                bookingService, bookingId, refundPaid
                        )
                );

                System.out.println(
                        "Booking " + bookingId + " cancelled."
                );
            }
        }
    }

    private static void handleUndo(CommandHistory commandHistory) {
        if (!commandHistory.canUndo()) {
            System.out.println("Nothing to undo.");
            return;
        }

        commandHistory.undo();
        System.out.println("Last action undone successfully.");
    }

    private static void handleRedo(CommandHistory commandHistory) {
        if (!commandHistory.canRedo()) {
            System.out.println("Nothing to redo.");
            return;
        }

        commandHistory.redo();
        System.out.println("Last action redone successfully.");
    }

    private static void viewAllBookings(BookingService bookingService) {
        List<Booking> bookings = bookingService.getAllBookings();

        if (bookings.isEmpty()) {
            System.out.println("No bookings recorded yet.");
            return;
        }

        System.out.println("\n--- All Bookings ---");

        for (Booking booking : bookings) {
            System.out.println(
                    booking + " | Total: " + booking.getTotalPrice()
            );
        }
    }

    private static void housekeepingMenu(
            HousekeepingService housekeepingService
    ) {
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

                System.out.println(
                        "Room " + roomNum + " is now CLEAN and AVAILABLE."
                );
            }

            case "2" -> {
                int roomNum = readInt("Enter Room Number for maintenance: ");
                housekeepingService.putUnderMaintenance(roomNum);

                System.out.println(
                        "Room " + roomNum + " is now under MAINTENANCE."
                );
            }

            case "3" -> {
                int roomNum = readInt("Enter Room Number to finish maintenance: ");
                housekeepingService.completeMaintenance(roomNum);

                System.out.println(
                        "Room " + roomNum
                                + " maintenance completed and is now AVAILABLE."
                );
            }

            case "4" -> {
                List<Room> dirtyRooms = housekeepingService.getDirtyRooms();

                if (dirtyRooms.isEmpty()) {
                    System.out.println("No dirty rooms right now.");

                } else {
                    for (Room room : dirtyRooms) {
                        System.out.println(room);
                    }
                }
            }

            default ->
                    System.out.println("Invalid housekeeping option.");
        }
    }

    private static void switchPricingPolicy(
            PricingService pricingService
    ) {
        System.out.println("\n--- Select Pricing Policy ---");

        System.out.println(
                "1. Standard Pricing Policy "
                        + "(Summer +20%, >=7 nights -10%, Membership Discount)"
        );

        System.out.println("2. Ramadan Offer Policy (15% Off)");
        System.out.print("Choose policy: ");

        String policyChoice = scanner.nextLine().trim();

        if ("1".equals(policyChoice)) {
            pricingService.setPricingPolicy(
                    new StandardPricingPolicy()
            );

            System.out.println("Switched to Standard Pricing Policy.");

        } else if ("2".equals(policyChoice)) {
            pricingService.setPricingPolicy(
                    new RamadanOfferPolicy()
            );

            System.out.println("Switched to Ramadan Offer Policy.");

        } else {
            System.out.println("Invalid policy choice.");
        }
    }

    private static DateRange readDateRange() {
        LocalDate checkIn = readDate(
                "Enter Check-In Date (YYYY-MM-DD): "
        );

        LocalDate checkOut = readDate(
                "Enter Check-Out Date (YYYY-MM-DD): "
        );

        return new DateRange(checkIn, checkOut);
    }

    private static LocalDate readDate(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();

        try {
            return LocalDate.parse(input);

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid date format. Please use YYYY-MM-DD "
                            + "(e.g. 2026-07-15)."
            );
        }
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();

        try {
            return Integer.parseInt(input);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid number: " + input
            );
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
}