package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Journal {
    private final List<JournalEntry> entries = new ArrayList<>();

    public void recordEntry(String registrationNumber,
                            LocalDateTime timestamp) {
        entries.add(new JournalEntry(
                registrationNumber, timestamp, EventType.ENTRY));
    }

    public void recordExit(String registrationNumber,
                           LocalDateTime timestamp) {
        entries.add(new JournalEntry(
                registrationNumber, timestamp, EventType.EXIT));
    }

    public List<JournalEntry> getEntries() {
        return List.copyOf(entries);
    }
}
