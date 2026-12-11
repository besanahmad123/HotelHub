package edu.najah.notification;

import edu.najah.audit.AuditLog;

public class AuditLogObserver implements BookingObserver {
    private final AuditLog auditLog;

    public AuditLogObserver(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    @Override
    public void update(BookingEvent event) {
        auditLog.record(event.getTimestamp() + " | " + event.getType()
                + " | booking " + event.getBooking().getId());
    }
}