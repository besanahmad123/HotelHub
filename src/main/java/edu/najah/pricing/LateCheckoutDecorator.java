package edu.najah.pricing;

import edu.najah.model.DateRange;
import edu.najah.model.Room;
import java.math.BigDecimal;

public class LateCheckoutDecorator extends PriceCalculatorDecorator {

    private static final BigDecimal LATE_CHECKOUT_FEE = new BigDecimal("25");

    public LateCheckoutDecorator(PriceCalculator wrappedCalculator) {
        super(wrappedCalculator);
    }

    @Override
    public BigDecimal calculateSubtotal(Room room, DateRange dateRange) {
        return super.calculateSubtotal(room, dateRange).add(LATE_CHECKOUT_FEE);
    }
}