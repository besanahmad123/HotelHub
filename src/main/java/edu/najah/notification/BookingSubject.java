package edu.najah.notification;

import java.util.ArrayList;
import java.util.List;

public class BookingSubject {
    private final List<BookingObserver> observers = new ArrayList<>();

    public void attach(BookingObserver observer) { observers.add(observer); }
    public void detach(BookingObserver observer) { observers.remove(observer); }

    public void notifyObservers(BookingEvent event) {
        for (BookingObserver observer : observers) {
            observer.update(event);
        }
    }
}