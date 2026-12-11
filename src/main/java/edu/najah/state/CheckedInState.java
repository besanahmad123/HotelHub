package edu.najah.state;

import edu.najah.exception.InvalidStateTransitionException;

import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;

public class CheckedInState implements BookingState {

    @Override
    public void confirm(Booking booking) {
        throw new InvalidStateTransitionException("Only pending bookings can be confirmed");
    }

    @Override
    public void checkIn(Booking booking) {
        throw new InvalidStateTransitionException("Only confirmed bookings can be checked in");
    }

    @Override
    public void checkOut(Booking booking) {
        booking.setState(new CheckedOutState());
    }

    @Override
    public void cancel(Booking booking) {
        booking.setState(new CancelledState());
    }

    @Override
    public void markNoShow(Booking booking) {
        throw new InvalidStateTransitionException("Only confirmed bookings can be marked as no-show");
    }

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CHECKED_IN;
    }
}