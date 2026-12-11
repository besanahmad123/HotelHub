
package edu.najah.payment;

import edu.najah.model.Money;

public interface PaymentGateway {

    PaymentResult pay(Money amount, String currency, String reference);

    PaymentResult refund(String transactionId, Money amount);
}
