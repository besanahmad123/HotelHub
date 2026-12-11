
package edu.najah.payment;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.najah.model.*;
import edu.najah.pricing.*;
import edu.najah.repository.*;
import edu.najah.service.*;

class RefundServiceTest {

    private InMemoryBookingRepository bookingRepository;
    private InMemoryPaymentRecordRepository paymentRecordRepository;
    private BookingService bookingService;
    private FakePaymentGateway gateway;
    private RefundService refundService;
    private Booking booking;

    private static class FakePaymentGateway implements PaymentGateway {

        boolean refundSuccessful = true;
        int refundCalls;
        Money refundedAmount;

        @Override
        public PaymentResult pay(Money amount, String currency, String reference) {
            return new PaymentResult(true, "TX-123", "Payment successful");
        }

        @Override
        public PaymentResult refund(String transactionId, Money amount) {
            refundCalls++;
            refundedAmount = amount;

            if (refundSuccessful) {
                return new PaymentResult(true, transactionId, "Refund successful");
            }

            return new PaymentResult(false, null, "Refund failed");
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

        booking = createBooking("B-1", guest, room);

        bookingRepository.save(booking);

        gateway = new FakePaymentGateway();

        refundService = new RefundService(
                bookingService,
                paymentRecordRepository,
                Map.of("PAYFAST", gateway),
                new RefundStrategyFactory(),
                Clock.fixed(
                        Instant.parse("2027-01-03T10:00:00Z"),
                        ZoneOffset.UTC
                )
        );
    }

    private Booking createBooking(String id, Guest guest, Room room) {
        return new Booking(
                id,
                guest,
                room,
                new DateRange(
                        LocalDate.of(2027, 1, 10),
                        LocalDate.of(2027, 1, 11)
                ),
                new Money(new BigDecimal("100.00"))
        );
    }

    private void confirmBookingWithPayment() {
        bookingService.confirmBooking("B-1");

        paymentRecordRepository.save(
                new PaymentRecord(
                        "B-1",
                        "PAYFAST",
                        "TX-123",
                        new Money(new BigDecimal("100.00"))
                )
        );
    }

    @Test
    void testPendingBookingCancelledWithoutRefund() {

        PaymentResult result = refundService.cancelBooking("B-1");

        assertTrue(result.isSuccessful());
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(0, gateway.refundCalls);
    }

    @Test
    void testFullRefundSevenDaysBeforeCheckIn() {

        confirmBookingWithPayment();

        PaymentResult result = refundService.cancelBooking("B-1");

        assertTrue(result.isSuccessful());
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(1, gateway.refundCalls);
        assertEquals(
                new BigDecimal("100.00"),
                gateway.refundedAmount.getAmount()
        );
    }

    @Test
    void testPartialRefundFiveDaysBeforeCheckIn() {

        confirmBookingWithPayment();

        Clock fiveDaysBefore = Clock.fixed(
                Instant.parse("2027-01-05T10:00:00Z"),
                ZoneOffset.UTC
        );

        refundService = new RefundService(
                bookingService,
                paymentRecordRepository,
                Map.of("PAYFAST", gateway),
                new RefundStrategyFactory(),
                fiveDaysBefore
        );

        PaymentResult result = refundService.cancelBooking("B-1");

        assertTrue(result.isSuccessful());
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(
                new BigDecimal("50.00"),
                gateway.refundedAmount.getAmount()
        );
    }

    @Test
    void testGoldMemberGetsFullRefund() {

        Guest goldGuest = new Guest(
                "G-2",
                "Gold Guest",
                new Email("gold@example.com"),
                MembershipLevel.GOLD
        );

        booking = createBooking("B-1", goldGuest, booking.getRoom());
        bookingRepository.save(booking);

        confirmBookingWithPayment();

        PaymentResult result = refundService.cancelBooking("B-1");

        assertTrue(result.isSuccessful());
        assertEquals(
                new BigDecimal("100.00"),
                gateway.refundedAmount.getAmount()
        );
    }

    @Test
    void testFailedRefundKeepsBookingConfirmed() {

        confirmBookingWithPayment();
        gateway.refundSuccessful = false;

        PaymentResult result = refundService.cancelBooking("B-1");

        assertFalse(result.isSuccessful());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(1, gateway.refundCalls);
    }
}
