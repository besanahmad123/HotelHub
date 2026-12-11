
package edu.najah.payment;

import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;
import edu.najah.service.BookingService;

import java.util.Map;

public class PaymentService {

    private final BookingService bookingService;
    private final PaymentRecordRepository paymentRecordRepository;
    private final Map<String, PaymentGateway> paymentGateways;
    private final String configuredProvider;

    public PaymentService(
            BookingService bookingService,
            PaymentRecordRepository paymentRecordRepository,
            Map<String, PaymentGateway> paymentGateways,
            String configuredProvider) {

        if (bookingService == null || paymentRecordRepository == null
                || paymentGateways == null || paymentGateways.isEmpty()
                || configuredProvider == null || configuredProvider.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment dependencies are required");
        }

        if (!paymentGateways.containsKey(configuredProvider)) {
            throw new IllegalArgumentException("Configured payment provider is not available");
        }

        this.bookingService = bookingService;
        this.paymentRecordRepository = paymentRecordRepository;
        this.paymentGateways = Map.copyOf(paymentGateways);
        this.configuredProvider = configuredProvider;
    }

    public PaymentResult processPayment(String bookingId, String currency) {

        if (bookingId == null || bookingId.trim().isEmpty()) {
            return new PaymentResult(false, null, "Booking ID is required");
        }

        if (currency == null || currency.trim().isEmpty()) {
            return new PaymentResult(false, null, "Currency is required");
        }

        var optionalBooking = bookingService.getBooking(bookingId);

        if (optionalBooking.isEmpty()) {
            return new PaymentResult(false, null, "Booking not found");
        }

        Booking booking = optionalBooking.get();

        if (booking.getStatus() != BookingStatus.PENDING) {
            return new PaymentResult(false, null, "Booking is not pending");
        }

        if (paymentRecordRepository.findByBookingId(bookingId).isPresent()) {
            return new PaymentResult(false, null, "Booking has already been paid");
        }

        PaymentGateway gateway = paymentGateways.get(configuredProvider);

        PaymentResult result = gateway.pay(
                booking.getTotalPrice(),
                currency,
                bookingId
        );

        if (!result.isSuccessful()) {
            return result;
        }

        PaymentRecord record = new PaymentRecord(
                bookingId,
                configuredProvider,
                result.getTransactionId(),
                booking.getTotalPrice()
        );

        paymentRecordRepository.save(record);

        bookingService.confirmBooking(bookingId);

        return new PaymentResult(
                true,
                result.getTransactionId(),
                "Payment successful and booking confirmed"
        );
    }
}
