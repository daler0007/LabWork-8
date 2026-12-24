package service;

import model.DailyRevenue;
import model.ParkingSession;
import model.Receipt;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public class DailyRevenueService {
    private final BillingService billingService;

    public DailyRevenueService() {
        this(new BillingService());
    }

    public DailyRevenueService(BillingService billingService) {
        this.billingService = Objects.requireNonNull(billingService);
    }

    public List<DailyRevenue> calculateDailyRevenue(
            List<ParkingSession> sessions) {

        Map<LocalDate, Long> dailyCents = new TreeMap<>();

        for (ParkingSession session : sessions) {
            Receipt receipt = billingService.createReceipt(
                    session.getRegistrationNumber(),
                    session.getEntryTime(),
                    session.getExitTime());

            if (receipt == null) {
                continue;
            }

            LocalDateTime current = session.getEntryTime();
            LocalDateTime exit = session.getExitTime();

            while (current.isBefore(exit)) {
                LocalDate date = current.toLocalDate();

                LocalDateTime nextDay =
                        date.plusDays(1).atStartOfDay();

                LocalDateTime end = exit.isBefore(nextDay)
                        ? exit : nextDay;

                double amount =
                        billingService.calculateAmount(current, end);

                long cents = Math.round(amount * 100);

                dailyCents.merge(date, cents, Long::sum);

                current = end;
            }
        }

        List<DailyRevenue> result = new ArrayList<>();

        dailyCents.forEach((date, cents) ->
                result.add(new DailyRevenue(date, cents / 100.0)));

        return result;
    }

    public double getTotalRevenue(List<DailyRevenue> revenueList) {
        long totalCents = 0;

        for (DailyRevenue revenue : revenueList) {
            totalCents += Math.round(revenue.getAmount() * 100);
        }

        return totalCents / 100.0;
    }
}