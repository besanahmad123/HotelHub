package edu.najah.payment;

import edu.najah.model.Money;

public interface RefundStrategy {

    Money calculateRefund(Money originalAmount);
}