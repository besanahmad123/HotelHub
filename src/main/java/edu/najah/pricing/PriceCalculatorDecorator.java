package edu.najah.pricing;

import edu.najah.model.DateRange;
import edu.najah.model.Room;
import java.math.BigDecimal;

public abstract class PriceCalculatorDecorator implements PriceCalculator {

    protected final PriceCalculator wrappedCalculator;

    protected PriceCalculatorDecorator(PriceCalculator wrappedCalculator) {
        if (wrappedCalculator == null) {
            throw new IllegalArgumentException("Wrapped calculator cannot be null");
        }
        this.wrappedCalculator = wrappedCalculator;
    }

    @Override
    public BigDecimal calculateSubtotal(Room room, DateRange dateRange) {
        return wrappedCalculator.calculateSubtotal(room, dateRange);
    }
}