package service;

import model.ParkingSession;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class ParkingSessionService {

    private final List<ParkingSession> sessions;

    public ParkingSessionService(List<ParkingSession> sessions) {
        this.sessions = new ArrayList<>(
                Objects.requireNonNull(sessions));
    }

    public long calculateParkingMinutes(ParkingSession session) {
        if (!isValidSession(session)) {
            return -1;
        }

        return Duration.between(
                session.getEntryTime(),
                session.getExitTime()
        ).toMinutes();
    }

    private boolean isValidSession(ParkingSession session) {
        return session != null
                && session.getRegistrationNumber() != null
                && session.getEntryTime() != null
                && session.getExitTime() != null
                && !session.getExitTime()
                .isBefore(session.getEntryTime());
    }

    private long getMinutesInRange(
            ParkingSession session,
            LocalDateTime start,
            LocalDateTime end) {

        LocalDateTime entry = session.getEntryTime();
        LocalDateTime exit = session.getExitTime();

        LocalDateTime actualStart =
                entry.isAfter(start) ? entry : start;

        LocalDateTime actualEnd =
                exit.isBefore(end) ? exit : end;

        if (!actualEnd.isAfter(actualStart)) {
            return 0;
        }

        return Duration.between(
                actualStart, actualEnd).toMinutes();
    }

    public int getShortSessionsCount(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        Map<String, Long> dailyMinutes = new HashMap<>();

        for (ParkingSession session : sessions) {
            if (!isValidSession(session)) {
                continue;
            }

            long minutes = getMinutesInRange(
                    session, start, end);

            if (minutes > 0) {
                dailyMinutes.merge(
                        session.getRegistrationNumber(),
                        minutes,
                        Long::sum);
            }
        }

        return (int) dailyMinutes.values().stream()
                .filter(minutes -> minutes < 30)
                .count();
    }

    public List<LocalDate> getParkingDays(
            String registrationNumber) {

        Set<LocalDate> days = new TreeSet<>();

        for (ParkingSession session : sessions) {
            if (!isValidSession(session)
                    || !session.getRegistrationNumber()
                    .equals(registrationNumber)) {
                continue;
            }

            LocalDate date =
                    session.getEntryTime().toLocalDate();

            while (date.atStartOfDay()
                    .isBefore(session.getExitTime())) {

                LocalDateTime start = date.atStartOfDay();

                if (getMinutesInRange(
                        session, start, start.plusDays(1)) > 0) {
                    days.add(date);
                }

                date = date.plusDays(1);
            }
        }

        return new ArrayList<>(days);
    }

    public Set<String> getCarsAtHour(LocalDate date, int hour) {
        if (hour < 0 || hour > 23) {
            throw new IllegalArgumentException(
                    "Час должен быть от 0 до 23");
        }

        LocalDateTime start = date.atTime(hour, 0);
        LocalDateTime end = start.plusHours(1);

        Set<String> cars = new TreeSet<>();

        for (ParkingSession session : sessions) {
            if (isValidSession(session)
                    && getMinutesInRange(session, start, end) > 0) {
                cars.add(session.getRegistrationNumber());
            }
        }

        return cars;
    }

    public Map<String, Long> getTop10CarsByMinutes() {
        Map<String, Long> totals = new HashMap<>();

        for (ParkingSession session : sessions) {
            long minutes = calculateParkingMinutes(session);

            if (minutes > 0) {
                totals.merge(
                        session.getRegistrationNumber(),
                        minutes,
                        Long::sum);
            }
        }

        Map<String, Long> result = new LinkedHashMap<>();

        totals.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue()
                        .reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(10)
                .forEach(entry -> result.put(
                        entry.getKey(), entry.getValue()));

        return result;
    }
}