package edu.najah.payment;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import edu.najah.model.*;

class RefundStrategyFactoryTest {

    private final RefundStrategyFactory factory =
            new RefundStrategyFactory();

    private Booking createBooking(
            LocalDate checkIn,
            MembershipLevel membershipLevel) {

        Guest guest = new Guest(
                "G-1",
                "Test Guest",
                new Email("test@example.com"),
                membershipLevel
        );

        Room room = new Room(
                101,
                RoomType.SINGLE,
                new Money(new BigDecimal("100.00"))
        );

        return new Booking(
                "B-1",
                guest,
                room,
                new DateRange(checkIn, checkIn.plusDays(1)),
                new Money(new BigDecimal("200.00"))
        );
    }

    @Test
    void testFullRefundSevenDaysBeforeCheckIn() {
        LocalDate today = LocalDate.of(2027, 1, 1);
        Booking booking = createBooking(
                today.plusDays(7), MembershipLevel.REGULAR);

        RefundStrategy strategy = factory.getStrategy(booking, today);

        assertEquals(
                new Money(new BigDecimal("200.00")),
                strategy.calculateRefund(booking.getTotalPrice())
        );
    }

    @Test
    void testPartialRefundTwoToSixDaysBeforeCheckIn() {
        LocalDate today = LocalDate.of(2027, 1, 1);
        Booking booking = createBooking(
                today.plusDays(5), MembershipLevel.REGULAR);

        RefundStrategy strategy = factory.getStrategy(booking, today);

        assertEquals(
                new Money(new BigDecimal("100.00")),
                strategy.calculateRefund(booking.getTotalPrice())
        );
    }

    @Test
    void testNoRefundLessThanTwoDaysBeforeCheckIn() {
        LocalDate today = LocalDate.of(2027, 1, 1);
        Booking booking = createBooking(
                today.plusDays(1), MembershipLevel.REGULAR);

        RefundStrategy strategy = factory.getStrategy(booking, today);

        assertEquals(
                new Money(new BigDecimal("0.00")),
                strategy.calculateRefund(booking.getTotalPrice())
        );
    }

    @Test
    void testGoldMemberAlwaysGetsFullRefund() {
        LocalDate today = LocalDate.of(2027, 1, 1);
        Booking booking = createBooking(
                today.plusDays(1), MembershipLevel.GOLD);

        RefundStrategy strategy = factory.getStrategy(booking, today);

        assertEquals(
                new Money(new BigDecimal("200.00")),
                strategy.calculateRefund(booking.getTotalPrice())
        );
    }
}