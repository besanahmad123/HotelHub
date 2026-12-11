package edu.najah.pricing;

import edu.najah.model.DateRange;
import edu.najah.model.Room;
import java.math.BigDecimal;

public class AirportPickupDecorator extends PriceCalculatorDecorator {

    private static final BigDecimal AIRPORT_PICKUP_FEE = new BigDecimal("20");

    public AirportPickupDecorator(PriceCalculator wrappedCalculator) {
        super(wrappedCalculator);
    }

    @Override
    public BigDecimal calculateSubtotal(Room room, DateRange dateRange) {
        return super.calculateSubtotal(room, dateRange).add(AIRPORT_PICKUP_FEE);
    }
}