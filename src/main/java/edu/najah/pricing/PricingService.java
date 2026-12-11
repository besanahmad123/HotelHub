package edu.najah.pricing;

import edu.najah.model.DateRange;
import edu.najah.model.Guest;
import edu.najah.model.Money;
import edu.najah.model.Room;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

public class PricingService {

    private static final BigDecimal VAT_MULTIPLIER = new BigDecimal("1.16");
    private static final Map<ExtraType, UnaryOperator<PriceCalculator>> DECORATOR_FACTORIES =
            new EnumMap<>(ExtraType.class);

    static {
        DECORATOR_FACTORIES.put(ExtraType.EXTRA_BED, ExtraBedDecorator::new);
        DECORATOR_FACTORIES.put(ExtraType.AIRPORT_PICKUP, AirportPickupDecorator::new);
        DECORATOR_FACTORIES.put(ExtraType.LATE_CHECKOUT, LateCheckoutDecorator::new);
    }

    private PricingPolicy activePolicy;

    public PricingService(PricingPolicy initialPolicy) {
        if (initialPolicy == null) {
            throw new IllegalArgumentException("Initial pricing policy is required");
        }
        this.activePolicy = initialPolicy;
    }

    public void setPricingPolicy(PricingPolicy policy) {
        if (policy == null) {
            throw new IllegalArgumentException("Pricing policy cannot be null");
        }
        this.activePolicy = policy;
    }

    public PricingPolicy getActivePolicy() {
        return activePolicy;
    }

    public PriceCalculator buildCalculator(List<ExtraType> extras) {
        PriceCalculator calculator = new BasePriceCalculator();
        if (extras != null) {
            for (ExtraType extra : extras) {
                UnaryOperator<PriceCalculator> wrapper = DECORATOR_FACTORIES.get(extra);
                if (wrapper != null) {
                    calculator = wrapper.apply(calculator);
                }
            }
        }
        return calculator;
    }

    public Money calculateTotalPrice(Room room, Guest guest, DateRange dateRange, List<ExtraType> extras) {
        if (room == null || guest == null || dateRange == null) {
            throw new IllegalArgumentException("Room, guest, and date range are required");
        }
        PriceCalculator calculator = buildCalculator(extras);
        BigDecimal subtotal = calculator.calculateSubtotal(room, dateRange);
        BigDecimal adjusted = activePolicy.applyAdjustments(subtotal, guest, dateRange);
        BigDecimal withVat = adjusted.multiply(VAT_MULTIPLIER);
        return new Money(withVat);
    }
}