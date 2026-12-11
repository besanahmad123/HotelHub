package edu.najah.pricing;

import edu.najah.model.DateRange;
import edu.najah.model.Guest;
import java.math.BigDecimal;

public class RamadanOfferPolicy implements PricingPolicy {

    private static final BigDecimal RAMADAN_MULTIPLIER = new BigDecimal("0.85");

    @Override
    public BigDecimal applyAdjustments(BigDecimal subtotal, Guest guest, DateRange dateRange) {
        return subtotal.multiply(RAMADAN_MULTIPLIER);
    }

    @Override
    public String getName() {
        return "Ramadan Offer Policy";
    }
}