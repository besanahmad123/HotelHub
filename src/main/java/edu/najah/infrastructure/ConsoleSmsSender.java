package edu.najah.infrastructure;

import edu.najah.notification.SmsSender;

public class ConsoleSmsSender implements SmsSender {
    @Override
    public void send(String phoneNumber, String message) {
        System.out.println("[SMS] To: " + phoneNumber + " | " + message);
    }
}