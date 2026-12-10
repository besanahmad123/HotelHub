package edu.najah.pricing;

import edu.najah.model.DateRange;
import edu.najah.model.Guest;
import edu.najah.model.MembershipLevel;
import java.math.BigDecimal;
import java.time.Month;
import java.util.EnumMap;
import java.util.Map;

public class StandardPricingPolicy implements PricingPolicy {

    private static final BigDecimal SUMMER_MULTIPLIER = new BigDecimal("1.20");
    private static final BigDecimal LONG_STAY_MULTIPLIER = new BigDecimal("0.90");
    private static final Map<MembershipLevel, BigDecimal> MEMBERSHIP_MULTIPLIERS = new EnumMap<>(MembershipLevel.class);

    static {
        MEMBERSHIP_MULTIPLIERS.put(MembershipLevel.REGULAR, BigDecimal.ONE);
        MEMBERSHIP_MULTIPLIERS.put(MembershipLevel.SILVER, new BigDecimal("0.95"));
        MEMBERSHIP_MULTIPLIERS.put(MembershipLevel.GOLD, new BigDecimal("0.90"));
    }

    @Override
    public BigDecimal applyAdjustments(BigDecimal subtotal, Guest guest, DateRange dateRange) {
        BigDecimal current = subtotal;

        Month checkInMonth = dateRange.getCheckIn().getMonth();
        if (checkInMonth == Month.JULY || checkInMonth == Month.AUGUST) {
            current = current.multiply(SUMMER_MULTIPLIER);
        }

        if (dateRange.getNights() >= 7) {
            current = current.multiply(LONG_STAY_MULTIPLIER);
        }

        BigDecimal memberFactor = MEMBERSHIP_MULTIPLIERS.getOrDefault(guest.getMembershipLevel(), BigDecimal.ONE);
        current = current.multiply(memberFactor);

        return current;
    }

    @Override
    public String getName() {
        return "Standard Pricing Policy";
    }
}