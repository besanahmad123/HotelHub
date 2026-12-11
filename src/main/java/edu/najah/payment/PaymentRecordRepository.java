
package edu.najah.payment;

import java.util.Optional;

public interface PaymentRecordRepository {

    void save(PaymentRecord record);

    Optional<PaymentRecord> findByBookingId(String bookingId);
}
