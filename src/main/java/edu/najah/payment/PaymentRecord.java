
package edu.najah.payment;

import edu.najah.model.Money;

public class PaymentRecord {

    private final String bookingId;
    private final String provider;
    private final String transactionId;
    private final Money amount;

    public PaymentRecord(String bookingId, String provider,
                         String transactionId, Money amount) {

        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking ID is required");
        }
        if (provider == null || provider.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment provider is required");
        }
        if (amount == null) {
            throw new IllegalArgumentException("Payment amount is required");
        }

        this.bookingId = bookingId;
        this.provider = provider;
        this.transactionId = transactionId;
        this.amount = amount;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getProvider() {
        return provider;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Money getAmount() {
        return amount;
    }
}
