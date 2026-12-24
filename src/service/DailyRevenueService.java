
package service;

import model.DailyRevenue;
import model.ParkingSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DailyRevenueService {

    private static final double PRICE_PER_PERIOD = 0.10;
    private static final int PERIOD_MINUTES = 5;

    public List<DailyRevenue> calculateDailyRevenue(
            List<ParkingSession> sessions) {

        List<DailyRevenue> dailyRevenueList = new ArrayList<>();

        try {
            if (sessions == null) {
                throw new IllegalArgumentException(
                        "Session list cannot be null");
            }

            for (ParkingSession session : sessions) {

                if (session == null
                        || session.getEntryTime() == null
                        || session.getExitTime() == null) {
                    continue;
                }

                LocalDateTime entryTime = session.getEntryTime();
                LocalDateTime exitTime = session.getExitTime();

                if (exitTime.isBefore(entryTime)) {
                    continue;
                }

                LocalDate date = entryTime.toLocalDate();

                while (!date.isAfter(exitTime.toLocalDate())) {

                    LocalDateTime paidStart = date.atTime(9, 0);
                    LocalDateTime paidEnd = date.atTime(21, 0);

                    LocalDateTime start = entryTime;
                    LocalDateTime end = exitTime;

                    if (start.isBefore(paidStart)) {
                        start = paidStart;
                    }

                    if (end.isAfter(paidEnd)) {
                        end = paidEnd;
                    }

                    if (end.isAfter(start)) {

                        long startMinutes =
                                start.getHour() * 60 + start.getMinute();

                        long endMinutes =
                                end.getHour() * 60 + end.getMinute();

                        long minutes = endMinutes - startMinutes;

                        long periods =
                                (minutes + PERIOD_MINUTES - 1)
                                        / PERIOD_MINUTES;

                        double amount = periods * PRICE_PER_PERIOD;

                        addDailyRevenue(
                                dailyRevenueList,
                                date,
                                amount);
                    }

                    date = date.plusDays(1);
                }
            }

        } catch (Exception e) {
            System.out.println(
                    "Error calculating daily revenue: " + e.getMessage());
        }

        return dailyRevenueList;
    }

    private void addDailyRevenue(
            List<DailyRevenue> revenueList,
            LocalDate date,
            double amount) {

        for (DailyRevenue revenue : revenueList) {

            if (revenue.getDate().equals(date)) {
                revenue.addAmount(amount);
                return;
            }
        }

        revenueList.add(new DailyRevenue(date, amount));
    }

    public double getTotalRevenue(List<DailyRevenue> revenueList) {

        double total = 0;

        try {
            if (revenueList == null) {
                throw new IllegalArgumentException(
                        "Revenue list cannot be null");
            }

            for (DailyRevenue revenue : revenueList) {
                if (revenue != null) {
                    total += revenue.getAmount();
                }
            }

            total = Math.round(total * 100.0) / 100.0;

        } catch (Exception e) {
            System.out.println(
                    "Error calculating total revenue: " + e.getMessage());
        }

        return total;
    }
}
