package edu.najah.notification;

import edu.najah.model.Booking;

public class SMSNotification implements BookingObserver {
    private final SmsSender smsSender;

    public SMSNotification(SmsSender smsSender) {
        this.smsSender = smsSender;
    }

    @Override
    public void update(BookingEvent event) {
        Booking booking = event.getBooking();
        booking.getGuest().getPhoneNumber().ifPresent(phone ->
                smsSender.send(phone, "Booking " + booking.getId() + ": " + event.getType()));
    }
}