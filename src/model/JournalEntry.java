package model;

import java.time.LocalDateTime;

public class JournalEntry {
    private final String registrationNumber;
    private final LocalDateTime timestamp;
    private final EventType eventType;

    public JournalEntry(String registrationNumber,
                        LocalDateTime timestamp,
                        EventType eventType) {
        this.registrationNumber = registrationNumber;
        this.timestamp = timestamp;
        this.eventType = eventType;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public EventType getEventType() {
        return eventType;
    }
}
