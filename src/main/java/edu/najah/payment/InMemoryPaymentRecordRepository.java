
package edu.najah.payment;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryPaymentRecordRepository implements PaymentRecordRepository {

    private final Map<String, PaymentRecord> records = new HashMap<>();

    @Override
    public void save(PaymentRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("Payment record is required");
        }

        records.put(record.getBookingId(), record);
    }

    @Override
    public Optional<PaymentRecord> findByBookingId(String bookingId) {
        return Optional.ofNullable(records.get(bookingId));
    }
}
