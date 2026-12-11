package edu.najah.notification;

public interface SmsSender {
    void send(String phoneNumber, String message);
}