
package edu.najah.payment;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.thirdparty.PayFastClient;

import edu.najah.model.Money;

public class PayFastAdapterTest {

    private static class FakePayFastClient extends PayFastClient {

        private int paymentResult = 0;
        private int refundResult = 0;
        private long receivedAmount;

        @Override
        public int makeTxn(String merchantKey, long amountInCents, String currencyIso) {
            receivedAmount = amountInCents;
            return paymentResult;
        }

        @Override
        public int reverseTxn(String merchantKey, long amountInCents) {
            receivedAmount = amountInCents;
            return refundResult;
        }
    }

    @Test
    public void testSuccessfulPayment() {

        FakePayFastClient client = new FakePayFastClient();

        PayFastAdapter adapter = new PayFastAdapter(client, "test-key");

        PaymentResult result = adapter.pay(
                new Money(new BigDecimal("25.50")),
                "USD",
                "BOOK-1"
        );

        assertTrue(result.isSuccessful());
        assertEquals(2550L, client.receivedAmount);
    }

    @Test
    public void testPaymentExceedsProviderLimit() {

        FakePayFastClient client = new FakePayFastClient();
        client.paymentResult = 451;

        PayFastAdapter adapter = new PayFastAdapter(client, "test-key");

        PaymentResult result = adapter.pay(
                new Money(new BigDecimal("6000.00")),
                "USD",
                "BOOK-2"
        );

        assertFalse(result.isSuccessful());
        assertEquals("Payment amount exceeds provider limit", result.getMessage());
    }

    @Test
    public void testSuccessfulRefund() {

        FakePayFastClient client = new FakePayFastClient();

        PayFastAdapter adapter = new PayFastAdapter(client, "test-key");

        PaymentResult result = adapter.refund(
                "TXN-12345",
                new Money(new BigDecimal("15.00"))
        );

        assertTrue(result.isSuccessful());
        assertEquals(1500L, client.receivedAmount);
    }
}
