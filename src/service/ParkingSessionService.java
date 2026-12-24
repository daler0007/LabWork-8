
package service;

import model.ParkingSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ParkingSessionService {

    private List<ParkingSession> sessions;

    public ParkingSessionService(List<ParkingSession> sessions) {

        if (sessions == null) {
            throw new IllegalArgumentException(
                    "Session list cannot be null");
        }

        this.sessions = sessions;
    }


    public long calculateParkingMinutes(
            ParkingSession session) {

        try {

            if (session == null
                    || session.getEntryTime() == null
                    || session.getExitTime() == null) {

                throw new IllegalArgumentException(
                        "Invalid parking session");
            }

            LocalDateTime entryTime = session.getEntryTime();
            LocalDateTime exitTime = session.getExitTime();

            if (exitTime.isBefore(entryTime)) {
                throw new IllegalArgumentException(
                        "Exit time cannot be before entry time");
            }

            long totalMinutes = 0;

            LocalDateTime current = entryTime;

            while (current.toLocalDate()
                    .isBefore(exitTime.toLocalDate())) {

                totalMinutes += (24 - current.getHour()) * 60
                        - current.getMinute();

                current = current.toLocalDate()
                        .plusDays(1).atStartOfDay();
            }

            totalMinutes += (exitTime.getHour()
                    - current.getHour()) * 60
                    + exitTime.getMinute()
                    - current.getMinute();

            return totalMinutes;

        } catch (Exception e) {

            System.out.println(
                    "Error calculating parking time: "
                            + e.getMessage());

            return -1;
        }
    }


    public int getShortSessionsCount(LocalDate date) {

        try {

            if (date == null) {
                throw new IllegalArgumentException(
                        "Date cannot be null");
            }

            int count = 0;

            for (ParkingSession session : sessions) {

                if (session == null
                        || session.getEntryTime() == null
                        || session.getExitTime() == null) {
                    continue;
                }

                if (session.getEntryTime()
                        .toLocalDate().equals(date)) {

                    long minutes = calculateParkingMinutes(session);

                    if (minutes >= 0 && minutes < 30) {
                        count++;
                    }
                }
            }

            return count;

        } catch (Exception e) {

            System.out.println(
                    "Error counting short sessions: "
                            + e.getMessage());

            return 0;
        }
    }


    public List<LocalDate> getParkingDays(
            String registrationNumber) {

        List<LocalDate> days = new ArrayList<>();

        try {

            if (registrationNumber == null
                    || registrationNumber.isBlank()) {

                throw new IllegalArgumentException(
                        "Registration number cannot be empty");
            }

            for (ParkingSession session : sessions) {

                if (session == null
                        || session.getEntryTime() == null
                        || session.getRegistrationNumber() == null) {
                    continue;
                }

                if (session.getRegistrationNumber()
                        .equals(registrationNumber)) {

                    LocalDate date = session.getEntryTime()
                            .toLocalDate();

                    if (!days.contains(date)) {
                        days.add(date);
                    }
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Error getting parking days: "
                            + e.getMessage());
        }

        return days;
    }
}
