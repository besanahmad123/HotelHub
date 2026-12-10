package edu.najah.pricing;

import edu.najah.model.DateRange;
import edu.najah.model.Guest;
import java.math.BigDecimal;

public interface PricingPolicy {
    BigDecimal applyAdjustments(BigDecimal subtotal, Guest guest, DateRange dateRange);
    String getName();
}