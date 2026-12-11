
package edu.najah.payment;

import com.thirdparty.GlobalPayGateway;
import edu.najah.model.Money;

public class GlobalPayAdapter implements PaymentGateway {

    private final GlobalPayGateway gateway;
    private final String apiToken;

    public GlobalPayAdapter(GlobalPayGateway gateway, String apiToken) {
        if (gateway == null) {
            throw new IllegalArgumentException("GlobalPay gateway is required");
        }
        if (apiToken == null || apiToken.trim().isEmpty()) {
            throw new IllegalArgumentException("API token is required");
        }

        this.gateway = gateway;
        this.apiToken = apiToken;
    }

    @Override
    public PaymentResult pay(Money amount, String currency, String reference) {

        if (amount == null || amount.getAmount().signum() <= 0) {
            return new PaymentResult(false, null, "Invalid payment amount");
        }

        if (currency == null || currency.trim().isEmpty()) {
            return new PaymentResult(false, null, "Currency is required");
        }

        try {
            String transactionId = gateway.charge(
                    apiToken,
                    amount.getAmount(),
                    currency,
                    reference
            );

            return new PaymentResult(true, transactionId, "Payment successful");

        } catch (GlobalPayGateway.GlobalPayException e) {
            return new PaymentResult(false, null, "Payment declined");
        }
    }

    @Override
    public PaymentResult refund(String transactionId, Money amount) {

        if (amount == null || amount.getAmount().signum() <= 0) {
            return new PaymentResult(false, null, "Invalid refund amount");
        }

        if (transactionId == null || transactionId.trim().isEmpty()) {
            return new PaymentResult(false, null, "Transaction ID is required");
        }

        try {
            gateway.refund(
                    apiToken,
                    transactionId,
                    amount.getAmount()
            );

            return new PaymentResult(true, transactionId, "Refund successful");

        } catch (GlobalPayGateway.GlobalPayException e) {
            return new PaymentResult(false, null, "Refund failed");
        }
    }
}
