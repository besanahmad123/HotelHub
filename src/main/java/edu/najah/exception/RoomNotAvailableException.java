package edu.najah.exception;

public class RoomNotAvailableException extends IllegalStateException {

    public RoomNotAvailableException(String message) {
        super(message);
    }
}
