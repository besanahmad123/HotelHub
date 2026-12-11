package edu.najah.payment;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.najah.model.*;
import edu.najah.pricing.*;
import edu.najah.repository.*;
import edu.najah.service.*;

class PaymentServiceTest {

    private InMemoryBookingRepository bookingRepository;
    private InMemoryPaymentRecordRepository paymentRecordRepository;
    private BookingService bookingService;
    private FakePaymentGateway gateway;
    private PaymentService paymentService;
    private Booking booking;

    private static class FakePaymentGateway implements PaymentGateway {

        boolean successful = true;
        int payCalls;

        @Override
        public PaymentResult pay(Money amount, String currency, String reference) {
            payCalls++;

            if (successful) {
                return new PaymentResult(true, "TX-123", "Payment successful");
            }

            return new PaymentResult(false, null, "Payment declined");
        }

        @Override
        public PaymentResult refund(String transactionId, Money amount) {
            return new PaymentResult(true, transactionId, "Refund successful");
        }
    }

    @BeforeEach
    void setUp() {

        InMemoryRoomRepository roomRepository = new InMemoryRoomRepository();
        bookingRepository = new InMemoryBookingRepository();
        paymentRecordRepository = new InMemoryPaymentRecordRepository();

        Room room = new Room(
                101,
                RoomType.SINGLE,
                new Money(new BigDecimal("100.00"))
        );

        roomRepository.save(room);

        PricingService pricingService =
                new PricingService(new StandardPricingPolicy());

        HousekeepingService housekeepingService =
                new HousekeepingService(roomRepository);

        bookingService = new BookingService(
                roomRepository,
                bookingRepository,
                pricingService,
                housekeepingService,
                null,
                Clock.systemUTC()
        );

        Guest guest = new Guest(
                "G-1",
                "Test Guest",
                new Email("test@example.com"),
                MembershipLevel.REGULAR
        );

        booking = new Booking(
                "B-1",
                guest,
                room,
                new DateRange(
                        LocalDate.of(2027, 1, 10),
                        LocalDate.of(2027, 1, 11)
                ),
                new Money(new BigDecimal("100.00"))
        );

        bookingRepository.save(booking);

        gateway = new FakePaymentGateway();

        paymentService = new PaymentService(
                bookingService,
                paymentRecordRepository,
                Map.of("PAYFAST", gateway),
                "PAYFAST"
        );
    }

    @Test
    void testSuccessfulPaymentConfirmsBooking() {

        PaymentResult result =
                paymentService.processPayment("B-1", "USD");

        assertTrue(result.isSuccessful());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertTrue(paymentRecordRepository.findByBookingId("B-1").isPresent());
        assertEquals(1, gateway.payCalls);
    }

    @Test
    void testDeclinedPaymentKeepsBookingPending() {

        gateway.successful = false;

        PaymentResult result =
                paymentService.processPayment("B-1", "USD");

        assertFalse(result.isSuccessful());
        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertTrue(paymentRecordRepository.findByBookingId("B-1").isEmpty());
        assertEquals(1, gateway.payCalls);
    }

    @Test
    void testPaymentForNonExistingBooking() {

        PaymentResult result =
                paymentService.processPayment("UNKNOWN", "USD");

        assertFalse(result.isSuccessful());
        assertEquals(0, gateway.payCalls);
    }

    @Test
    void testDuplicatePaymentIsRejected() {

        PaymentResult firstResult =
                paymentService.processPayment("B-1", "USD");

        PaymentResult secondResult =
                paymentService.processPayment("B-1", "USD");

        assertTrue(firstResult.isSuccessful());
        assertFalse(secondResult.isSuccessful());
        assertEquals(1, gateway.payCalls);
    }
}