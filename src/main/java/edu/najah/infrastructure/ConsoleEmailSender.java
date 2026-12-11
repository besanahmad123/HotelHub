package edu.najah.infrastructure;

import edu.najah.notification.EmailSender;

public class ConsoleEmailSender implements EmailSender {
    @Override
    public void send(String to, String subject, String body) {
        System.out.println("[EMAIL] To: " + to + " | " + subject + " | " + body);
    }
}