package edu.najah.notification;

import edu.najah.model.Booking;

public class EmailNotification implements BookingObserver {
    private final EmailSender emailSender;

    public EmailNotification(EmailSender emailSender) {
        this.emailSender = emailSender;
    }

    @Override
    public void update(BookingEvent event) {
        Booking booking = event.getBooking();
        String to = booking.getGuest().getEmail().getValue();
        emailSender.send(to, "Booking update: " + event.getType(),
                "Your booking " + booking.getId() + " is now " + event.getType());
    }
}