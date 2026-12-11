package edu.najah.state;

import edu.najah.exception.InvalidStateTransitionException;

import edu.najah.model.Booking;
import edu.najah.model.BookingStatus;

public class ConfirmedState implements BookingState {

    @Override
    public void confirm(Booking booking) {
        throw new InvalidStateTransitionException("Only pending bookings can be confirmed");
    }

    @Override
    public void checkIn(Booking booking) {
        booking.setState(new CheckedInState());
    }

    @Override
    public void checkOut(Booking booking) {
        throw new InvalidStateTransitionException("Only checked-in bookings can be checked out");
    }

    @Override
    public void cancel(Booking booking) {
        booking.setState(new CancelledState());
    }

    @Override
    public void markNoShow(Booking booking) {
        booking.setState(new NoShowState());
    }

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CONFIRMED;
    }
}