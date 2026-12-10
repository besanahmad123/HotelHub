package edu.najah.notification;

import edu.najah.model.Booking;

public interface BookingSubject {
    void notifyObservers(Booking booking, String eventMessage);
}