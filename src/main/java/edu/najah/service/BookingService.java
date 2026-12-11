package edu.najah.service;

import edu.najah.exception.RoomNotAvailableException;
import edu.najah.model.Booking;
import edu.najah.builder.BookingBuilder;
import edu.najah.model.BookingStatus;
import edu.najah.model.DateRange;
import edu.najah.model.Guest;
import edu.najah.model.Room;
import edu.najah.model.RoomStatus;
import edu.najah.notification.BookingEvent;
import edu.najah.notification.BookingEventType;
import edu.najah.notification.BookingSubject;
import edu.najah.pricing.ExtraType;
import edu.najah.pricing.PricingService;
import edu.najah.repository.BookingRepository;
import edu.najah.repository.RoomRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingService {

    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final PricingService pricingService;
    private final HousekeepingService housekeepingService;
    private final BookingSubject bookingSubject;
    private final Clock clock;

    public BookingService(
            RoomRepository roomRepository,
            BookingRepository bookingRepository,
            PricingService pricingService,
            HousekeepingService housekeepingService,
            BookingSubject bookingSubject,
            Clock clock) {
        if (roomRepository == null || bookingRepository == null
                || pricingService == null || housekeepingService == null) {
            throw new IllegalArgumentException("Repositories, pricing service, and housekeeping service are required");
        }
        if (clock == null) {
            throw new IllegalArgumentException("Clock is required");
        }
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.pricingService = pricingService;
        this.housekeepingService = housekeepingService;
        this.bookingSubject = bookingSubject;
        this.clock = clock;
    }

    public Booking createBooking(
            String bookingId,
            Guest guest,
            int roomNumber,
            DateRange dateRange,
            List<ExtraType> extras) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking ID is required");
        }
        if (guest == null || dateRange == null) {
            throw new IllegalArgumentException("Guest and date range are required");
        }
        if (bookingRepository.findById(bookingId.trim()).isPresent()) {
            throw new IllegalArgumentException("Booking ID already exists: " + bookingId);
        }

        Room room = roomRepository.findByRoomNumber(roomNumber)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomNumber));

        if (room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new RoomNotAvailableException("Room " + roomNumber + " is currently under maintenance");
        }

        if (!isRoomAvailableForRange(roomNumber, dateRange)) {
            throw new RoomNotAvailableException("Room " + roomNumber + " is not available for " + dateRange);
        }

        Booking booking = new BookingBuilder()
                .id(bookingId)
                .guest(guest)
                .room(room)
                .dateRange(dateRange)
                .extras(extras)
                .pricingService(pricingService)
                .build();
        bookingRepository.save(booking);
        notifyObservers(booking, BookingEventType.BOOKING_CREATED);
        return booking;
    }

    public void confirmBooking(String bookingId) {
        Booking booking = getBookingOrThrow(bookingId);
        booking.confirm();
        bookingRepository.save(booking);
        notifyObservers(booking, BookingEventType.BOOKING_CONFIRMED);
    }

    public void checkIn(String bookingId) {
        Booking booking = getBookingOrThrow(bookingId);
        Room room = booking.getRoom();
        if (!room.isAvailableForBooking()) {
            throw new RoomNotAvailableException("Room " + room.getRoomNumber() + " is not ready for check-in (status: " + room.getStatus() + ")");
        }
        booking.checkIn();
        room.setStatus(RoomStatus.OCCUPIED);
        roomRepository.save(room);
        bookingRepository.save(booking);
        notifyObservers(booking, BookingEventType.CHECKED_IN);
    }

    public void checkOut(String bookingId) {
        Booking booking = getBookingOrThrow(bookingId);
        Room room = booking.getRoom();
        booking.checkOut();
        room.setStatus(RoomStatus.AVAILABLE);
        roomRepository.save(room);
        housekeepingService.markRoomDirty(room.getRoomNumber());
        bookingRepository.save(booking);
        notifyObservers(booking, BookingEventType.CHECKED_OUT);
    }

    public void cancelBooking(String bookingId) {
        Booking booking = getBookingOrThrow(bookingId);
        BookingStatus previousStatus = booking.getStatus();
        booking.cancel();
        if (previousStatus == BookingStatus.CHECKED_IN) {
            Room room = booking.getRoom();
            room.setStatus(RoomStatus.AVAILABLE);
            roomRepository.save(room);
            housekeepingService.markRoomDirty(room.getRoomNumber());
        }
        bookingRepository.save(booking);
        notifyObservers(booking, BookingEventType.CANCELLED);
    }

    public boolean isRoomAvailableForRange(int roomNumber, DateRange dateRange) {
        List<Booking> existingBookings = bookingRepository.findByRoomNumber(roomNumber);
        for (Booking existing : existingBookings) {
            if (existing.isActive() && existing.getDateRange().overlaps(dateRange)) {
                return false;
            }
        }
        return true;
    }

    public List<Room> getAvailableRooms(DateRange dateRange) {
        if (dateRange == null) {
            throw new IllegalArgumentException("Date range is required");
        }
        List<Room> available = new ArrayList<>();
        for (Room room : roomRepository.findAll()) {
            if (room.getStatus() != RoomStatus.MAINTENANCE && isRoomAvailableForRange(room.getRoomNumber(), dateRange)) {
                available.add(room);
            }
        }
        return available;
    }

    public Optional<Booking> getBooking(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            return Optional.empty();
        }
        return bookingRepository.findById(bookingId.trim());
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    private Booking getBookingOrThrow(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking ID is required");
        }
        return bookingRepository.findById(bookingId.trim())
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));
    }

    private void notifyObservers(Booking booking, BookingEventType type) {
        if (bookingSubject != null) {
            bookingSubject.notifyObservers(new BookingEvent(booking, type, LocalDateTime.now(clock)));
        }
    }
}