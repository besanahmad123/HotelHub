
package edu.najah.payment;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.thirdparty.GlobalPayGateway;
import edu.najah.model.Money;

public class GlobalPayAdapterTest {

    @Test
    public void testSuccessfulPayment() {

        GlobalPayGateway gateway = new GlobalPayGateway();

        GlobalPayAdapter adapter = new GlobalPayAdapter(
                gateway, "test-token"
        );

        PaymentResult result = adapter.pay(
                new Money(new BigDecimal("150.00")),
                "USD",
                "BOOK-10"
        );

        assertTrue(result.isSuccessful());
        assertNotNull(result.getTransactionId());
        assertTrue(result.getTransactionId().startsWith("GP-"));
    }

    @Test
    public void testPaymentExceedsProviderLimit() {

        GlobalPayGateway gateway = new GlobalPayGateway();

        GlobalPayAdapter adapter = new GlobalPayAdapter(
                gateway, "test-token"
        );

        PaymentResult result = adapter.pay(
                new Money(new BigDecimal("3784.50")),
                "USD",
                "BOOK-11"
        );

        assertFalse(result.isSuccessful());
        assertEquals("Payment declined", result.getMessage());
    }

    @Test
    public void testSuccessfulRefund() {

        GlobalPayGateway gateway = new GlobalPayGateway();

        GlobalPayAdapter adapter = new GlobalPayAdapter(
                gateway, "test-token"
        );

        PaymentResult result = adapter.refund(
                "GP-12345",
                new Money(new BigDecimal("50.00"))
        );

        assertTrue(result.isSuccessful());
        assertEquals("GP-12345", result.getTransactionId());
    }

    @Test
    public void testRefundWithoutTransactionId() {

        GlobalPayGateway gateway = new GlobalPayGateway();

        GlobalPayAdapter adapter = new GlobalPayAdapter(
                gateway, "test-token"
        );

        PaymentResult result = adapter.refund(
                null,
                new Money(new BigDecimal("50.00"))
        );

        assertFalse(result.isSuccessful());
        assertEquals("Transaction ID is required", result.getMessage());
    }
}
