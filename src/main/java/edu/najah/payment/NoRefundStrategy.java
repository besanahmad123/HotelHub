package edu.najah.payment;

import edu.najah.model.Money;
import java.math.BigDecimal;

public class NoRefundStrategy implements RefundStrategy {

    @Override
    public Money calculateRefund(Money originalAmount) {
        if (originalAmount == null) {
            throw new IllegalArgumentException("Original amount is required");
        }

        return new Money(BigDecimal.ZERO);
    }
}