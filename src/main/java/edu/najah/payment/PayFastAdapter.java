
package edu.najah.payment;

import com.thirdparty.PayFastClient;
import edu.najah.model.Money;

import java.math.RoundingMode;

public class PayFastAdapter implements PaymentGateway {

    private final PayFastClient client;
    private final String merchantKey;

    public PayFastAdapter(PayFastClient client, String merchantKey) {
        if (client == null) {
            throw new IllegalArgumentException("PayFast client is required");
        }
        if (merchantKey == null || merchantKey.trim().isEmpty()) {
            throw new IllegalArgumentException("Merchant key is required");
        }

        this.client = client;
        this.merchantKey = merchantKey;
    }

    @Override
    public PaymentResult pay(Money amount, String currency, String reference) {

        if (amount == null || amount.getAmount().signum() <= 0) {
            return new PaymentResult(false, null, "Invalid payment amount");
        }

        if (currency == null || currency.trim().isEmpty()) {
            return new PaymentResult(false, null, "Currency is required");
        }

        long cents = amount.getAmount()
                .setScale(2, RoundingMode.HALF_UP)
                .movePointRight(2)
                .longValueExact();

        int result = client.makeTxn(merchantKey, cents, currency);

        if (result == 0) {
            return new PaymentResult(true, null, "Payment successful");
        }

        if (result == 402) {
            return new PaymentResult(false, null, "Invalid payment amount");
        }

        if (result == 451) {
            return new PaymentResult(false, null, "Payment amount exceeds provider limit");
        }

        return new PaymentResult(false, null, "Payment failed");
    }

    @Override
    public PaymentResult refund(String transactionId, Money amount) {

        if (transactionId == null || transactionId.trim().isEmpty()) {
            return new PaymentResult(false, null, "Transaction ID is required");
        }

        if (amount == null || amount.getAmount().signum() <= 0) {
            return new PaymentResult(false, null, "Invalid refund amount");
        }

        long cents = amount.getAmount()
                .setScale(2, RoundingMode.HALF_UP)
                .movePointRight(2)
                .longValueExact();

        int result = client.reverseTxn(merchantKey, cents);

        if (result == 0) {
            return new PaymentResult(true, null, "Refund successful");
        }

        if (result == 402) {
            return new PaymentResult(false, null, "Invalid refund amount");
        }

        return new PaymentResult(false, null, "Refund failed");
    }
}
