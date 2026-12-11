package edu.najah.audit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AuditLog {
    private final List<String> entries = new ArrayList<>();

    public void record(String entry) {
        entries.add(entry);
        System.out.println("[AUDIT] " + entry);
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}