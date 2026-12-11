
package edu.najah.payment;

import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;
import edu.najah.model.Money;
import edu.najah.service.BookingService;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;

public class RefundService {

    private final BookingService bookingService;
    private final PaymentRecordRepository paymentRecordRepository;
    private final Map<String, PaymentGateway> paymentGateways;
    private final RefundStrategyFactory refundStrategyFactory;
    private final Clock clock;

    public RefundService(
            BookingService bookingService,
            PaymentRecordRepository paymentRecordRepository,
            Map<String, PaymentGateway> paymentGateways,
            RefundStrategyFactory refundStrategyFactory,
            Clock clock) {

        if (bookingService == null
                || paymentRecordRepository == null
                || paymentGateways == null
                || paymentGateways.isEmpty()
                || refundStrategyFactory == null
                || clock == null) {
            throw new IllegalArgumentException(
                    "Refund service dependencies are required"
            );
        }

        this.bookingService = bookingService;
        this.paymentRecordRepository = paymentRecordRepository;
        this.paymentGateways = Map.copyOf(paymentGateways);
        this.refundStrategyFactory = refundStrategyFactory;
        this.clock = clock;
    }

    public PaymentResult cancelBooking(String bookingId) {

        if (bookingId == null || bookingId.trim().isEmpty()) {
            return new PaymentResult(false, null, "Booking ID is required");
        }

        var optionalBooking = bookingService.getBooking(bookingId);

        if (optionalBooking.isEmpty()) {
            return new PaymentResult(false, null, "Booking not found");
        }

        Booking booking = optionalBooking.get();

        if (booking.getStatus() == BookingStatus.PENDING) {
            bookingService.cancelBooking(bookingId);

            return new PaymentResult(
                    true,
                    null,
                    "Pending booking cancelled without refund"
            );
        }

        // Checked-in bookings can be cancelled, but are not eligible for refunds.
        if (booking.getStatus() == BookingStatus.CHECKED_IN) {
            bookingService.cancelBooking(bookingId);

            return new PaymentResult(
                    true,
                    null,
                    "Checked-in booking cancelled without refund"
            );
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            return new PaymentResult(
                    false,
                    null,
                    "Booking cannot be cancelled or refunded in its current status"
            );
        }

        var optionalRecord =
                paymentRecordRepository.findByBookingId(bookingId);

        if (optionalRecord.isEmpty()) {
            return new PaymentResult(
                    false,
                    null,
                    "Payment record not found"
            );
        }

        PaymentRecord record = optionalRecord.get();

        PaymentGateway gateway =
                paymentGateways.get(record.getProvider());

        if (gateway == null) {
            return new PaymentResult(
                    false,
                    null,
                    "Original payment provider is unavailable"
            );
        }

        RefundStrategy strategy = refundStrategyFactory.getStrategy(
                booking,
                LocalDate.now(clock)
        );

        Money refundAmount =
                strategy.calculateRefund(record.getAmount());

        if (refundAmount.getAmount().signum() == 0) {
            bookingService.cancelBooking(bookingId);

            return new PaymentResult(
                    true,
                    null,
                    "Booking cancelled without refund"
            );
        }

        PaymentResult refundResult = gateway.refund(
                record.getTransactionId(),
                refundAmount
        );

        if (!refundResult.isSuccessful()) {
            return refundResult;
        }

        bookingService.cancelBooking(bookingId);

        return new PaymentResult(
                true,
                refundResult.getTransactionId(),
                "Refund successful and booking cancelled"
        );
    }
}
