package edu.najah.pricing;

import edu.najah.model.DateRange;
import edu.najah.model.Room;
import java.math.BigDecimal;

public interface PriceCalculator {
    BigDecimal calculateSubtotal(Room room, DateRange dateRange);
}