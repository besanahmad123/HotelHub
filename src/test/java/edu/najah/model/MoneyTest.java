package edu.najah.model;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

public class MoneyTest {

    @Test
    public void testMoneyRounding() {
        Money price = new Money(new BigDecimal("10.556"));
        assertEquals(new BigDecimal("10.56"), price.getAmount());
    }

    @Test
    public void testNegativeAmountThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Money(new BigDecimal("-5.00"));
        });
    }

    @Test
    public void testAddMoney() {
        Money m1 = new Money(new BigDecimal("20.00"));
        Money m2 = new Money(new BigDecimal("15.50"));
        Money total = m1.add(m2);
        assertEquals(new Money(new BigDecimal("35.50")), total);
    }

    @Test
    public void testSubtractMoney() {
        Money m1 = new Money(new BigDecimal("50.00"));
        Money m2 = new Money(new BigDecimal("20.00"));
        Money result = m1.subtract(m2);
        assertEquals(new Money(new BigDecimal("30.00")), result);
    }

    @Test
    public void testSubtractLargerAmountThrowsException() {
        Money small = new Money(new BigDecimal("10.00"));
        Money large = new Money(new BigDecimal("25.00"));
        assertThrows(IllegalArgumentException.class, () -> {
            small.subtract(large);
        });
    }

    @Test
    public void testMultiplyByNights() {
        Money nightPrice = new Money(new BigDecimal("40.00"));
        Money total = nightPrice.multiply(3);
        assertEquals(new Money(new BigDecimal("120.00")), total);
    }
}