package service;

import model.EventType;
import model.Journal;
import model.JournalEntry;
import model.ParkingSession;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JournalSessionConverter {

    public List<ParkingSession> convert(Journal journal) {
        Map<String, LocalDateTime> activeEntries = new HashMap<>();
        List<ParkingSession> sessions = new ArrayList<>();

        for (JournalEntry entry : journal.getEntries()) {
            String number = entry.getRegistrationNumber();
            LocalDateTime time = entry.getTimestamp();

            if (entry.getEventType() == EventType.ENTRY) {
                if (activeEntries.putIfAbsent(number, time) != null) {
                    throw new IllegalStateException(
                            "Повторный въезд: " + number);
                }
            } else {
                LocalDateTime entryTime = activeEntries.remove(number);

                if (entryTime == null || !time.isAfter(entryTime)) {
                    throw new IllegalStateException(
                            "Некорректный выезд: " + number);
                }

                sessions.add(new ParkingSession(
                        number, entryTime, time));
            }
        }

        if (!activeEntries.isEmpty()) {
            throw new IllegalStateException(
                    "Обнаружены незакрытые парковочные сессии");
        }

        return List.copyOf(sessions);
    }
}