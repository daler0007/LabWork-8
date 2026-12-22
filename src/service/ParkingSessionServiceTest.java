package service;

import model.ParkingSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ParkingSessionServiceTest {

    public static void main(String[] args) {

        List<ParkingSession> sessions = new ArrayList<>();

        sessions.add(new ParkingSession(
                "CAR-001",
                LocalDateTime.of(2026, 12, 22, 9, 0),
                LocalDateTime.of(2026, 12, 22, 9, 20)
        ));

        sessions.add(new ParkingSession(
                "CAR-001",
                LocalDateTime.of(2026, 12, 23, 10, 0),
                LocalDateTime.of(2026, 12, 23, 11, 0)
        ));

        sessions.add(new ParkingSession(
                "CAR-002",
                LocalDateTime.of(2026, 12, 22, 12, 0),
                LocalDateTime.of(2026, 12, 22, 12, 15)
        ));

        ParkingSessionService service =
                new ParkingSessionService(sessions);


        long minutes = service.calculateParkingMinutes(
                sessions.get(0));

        System.out.println("Parking minutes: " + minutes);


        int shortSessions =
                service.getShortSessionsCount(
                        LocalDate.of(2026, 12, 22));

        System.out.println(
                "Short sessions: " + shortSessions);

        List<LocalDate> days =
                service.getParkingDays("CAR-001");

        System.out.println("Parking days: " + days);
    }
}