package edu.najah.payment;

import edu.najah.model.Booking;
import edu.najah.model.MembershipLevel;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class RefundStrategyFactory {

    private final RefundStrategy fullRefundStrategy;
    private final RefundStrategy partialRefundStrategy;
    private final RefundStrategy noRefundStrategy;

    public RefundStrategyFactory() {
        this.fullRefundStrategy = new FullRefundStrategy();
        this.partialRefundStrategy = new PartialRefundStrategy();
        this.noRefundStrategy = new NoRefundStrategy();
    }

    public RefundStrategy getStrategy(Booking booking, LocalDate today) {

        if (booking == null || today == null) {
            throw new IllegalArgumentException("Booking and current date are required");
        }

        if (booking.getGuest().getMembershipLevel() == MembershipLevel.GOLD) {
            return fullRefundStrategy;
        }

        long daysUntilCheckIn = ChronoUnit.DAYS.between(
                today,
                booking.getDateRange().getCheckIn()
        );

        if (daysUntilCheckIn >= 7) {
            return fullRefundStrategy;
        }

        if (daysUntilCheckIn >= 2) {
            return partialRefundStrategy;
        }

        return noRefundStrategy;
    }
}