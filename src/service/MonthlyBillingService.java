
package service;

import model.MonthlyInvoice;
import model.ParkingSession;
import model.DailyRevenue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MonthlyBillingService {

    private final DailyRevenueService dailyRevenueService;

    public MonthlyBillingService() {
        this(new DailyRevenueService());
    }

    public MonthlyBillingService(DailyRevenueService dailyRevenueService) {
        this.dailyRevenueService = dailyRevenueService;
    }

    public List<MonthlyInvoice> createMonthlyInvoices(
            List<ParkingSession> sessions, int year, int month) {

        List<MonthlyInvoice> invoices = new ArrayList<>();

        try {
            if (sessions == null || month < 1 || month > 12 || year < 1) {
                throw new IllegalArgumentException(
                        "Invalid sessions, year or month");
            }

            LocalDateTime monthStart =
                    LocalDate.of(year, month, 1).atStartOfDay();

            LocalDateTime monthEnd = monthStart.plusMonths(1);

            List<String> carNumbers = new ArrayList<>();

            // Find cars that parked during this month
            for (ParkingSession session : sessions) {

                if (session == null
                        || session.getRegistrationNumber() == null
                        || session.getEntryTime() == null
                        || session.getExitTime() == null) {
                    continue;
                }

                LocalDateTime entry = session.getEntryTime();
                LocalDateTime exit = session.getExitTime();

                if (exit.isBefore(entry)) {
                    continue;
                }

                boolean overlapsMonth =
                        entry.isBefore(monthEnd)
                                && exit.isAfter(monthStart);

                if (overlapsMonth) {
                    String number = session.getRegistrationNumber();

                    if (!carNumbers.contains(number)) {
                        carNumbers.add(number);
                    }
                }
            }

            // Create invoice for each car
            for (String number : carNumbers) {

                int totalSessions = 0;
                long totalParkingMinutes = 0;
                double totalAmount = 0;

                for (ParkingSession session : sessions) {

                    if (session == null
                            || session.getRegistrationNumber() == null
                            || session.getEntryTime() == null
                            || session.getExitTime() == null) {
                        continue;
                    }

                    if (!session.getRegistrationNumber().equals(number)) {
                        continue;
                    }

                    LocalDateTime entry = session.getEntryTime();
                    LocalDateTime exit = session.getExitTime();

                    if (exit.isBefore(entry)) {
                        continue;
                    }

                    LocalDateTime start = entry;
                    LocalDateTime end = exit;

                    if (start.isBefore(monthStart)) {
                        start = monthStart;
                    }

                    if (end.isAfter(monthEnd)) {
                        end = monthEnd;
                    }

                    if (!end.isAfter(start)) {
                        continue;
                    }

                    totalSessions++;

                    totalParkingMinutes += calculateMinutes(start, end);

                    List<ParkingSession> oneSession = new ArrayList<>();
                    oneSession.add(session);

                    List<DailyRevenue> dailyRevenue =
                            dailyRevenueService.calculateDailyRevenue(
                                    oneSession);

                    for (DailyRevenue revenue : dailyRevenue) {

                        if (revenue.getDate().getYear() == year
                                && revenue.getDate().getMonthValue() == month) {

                            totalAmount += revenue.getAmount();
                        }
                    }
                }

                totalAmount =
                        Math.round(totalAmount * 100.0) / 100.0;

                MonthlyInvoice invoice = new MonthlyInvoice(
                        number,
                        year,
                        month,
                        totalSessions,
                        totalParkingMinutes,
                        totalAmount
                );

                invoices.add(invoice);
            }

        } catch (Exception e) {
            System.out.println(
                    "Error creating monthly invoices: " + e.getMessage());
        }

        return invoices;
    }

    private long calculateMinutes(
            LocalDateTime start,
            LocalDateTime end) {

        long totalMinutes = 0;
        LocalDateTime current = start;

        while (current.toLocalDate().isBefore(end.toLocalDate())) {

            totalMinutes +=
                    (24 - current.getHour()) * 60
                            - current.getMinute();

            current = current.toLocalDate().plusDays(1).atStartOfDay();
        }

        totalMinutes +=
                (end.getHour() - current.getHour()) * 60
                        + end.getMinute() - current.getMinute();

        return totalMinutes;
    }
}
