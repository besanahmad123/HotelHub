package edu.najah.pricing;

import edu.najah.model.DateRange;
import edu.najah.model.Room;
import java.math.BigDecimal;

public class ExtraBedDecorator extends PriceCalculatorDecorator {

    private static final BigDecimal EXTRA_BED_PER_NIGHT = new BigDecimal("15");

    public ExtraBedDecorator(PriceCalculator wrappedCalculator) {
        super(wrappedCalculator);
    }

    @Override
    public BigDecimal calculateSubtotal(Room room, DateRange dateRange) {
        BigDecimal base = super.calculateSubtotal(room, dateRange);
        BigDecimal extraCost = EXTRA_BED_PER_NIGHT.multiply(BigDecimal.valueOf(dateRange.getNights()));
        return base.add(extraCost);
    }
}