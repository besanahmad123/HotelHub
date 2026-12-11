package edu.najah.state;

import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;

public interface BookingState {

    void confirm(Booking booking);

    void checkIn(Booking booking);

    void checkOut(Booking booking);

    void cancel(Booking booking);

    void markNoShow(Booking booking);

    BookingStatus getStatus();
}