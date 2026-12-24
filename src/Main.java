import model.DailyRevenue;
import model.MonthlyInvoice;
import model.ParkingSession;
import model.Receipt;
import service.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        TariffService tariffService = TariffSettings.configure(scanner);
        BillingService billingService = new BillingService(tariffService);

        System.out.println("Запускаю симуляцию...");

        Simulation simulation = new Simulation(
                Config.CARS,
                Config.SPOTS,
                Config.DAYS,
                Config.STEP_MINUTES,
                Config.CHANCE,
                LocalDate.of(2026, 11, 1)
        );

        simulation.run();

        List<ParkingSession> sessions =
                new JournalSessionConverter()
                        .convert(simulation.getJournal());

        List<Receipt> receipts = new ArrayList<>();

        for (ParkingSession session : sessions) {
            Receipt receipt = billingService.createReceipt(
                    session.getRegistrationNumber(),
                    session.getEntryTime(),
                    session.getExitTime());

            if (receipt != null) {
                receipts.add(receipt);
            }
        }

        DailyRevenueService dailyRevenueService =
                new DailyRevenueService(billingService);

        List<DailyRevenue> revenue =
                dailyRevenueService.calculateDailyRevenue(sessions);

        MonthlyBillingService monthlyBillingService =
                new MonthlyBillingService(dailyRevenueService);

        List<MonthlyInvoice> invoices = new ArrayList<>();

        YearMonth month = YearMonth.from(simulation.getStartDate());

        YearMonth lastMonth = YearMonth.from(
                simulation.getStartDate()
                        .plusDays(simulation.getDays() - 1));

        while (!month.isAfter(lastMonth)) {
            invoices.addAll(
                    monthlyBillingService.createMonthlyInvoices(
                            sessions,
                            month.getYear(),
                            month.getMonthValue()));

            month = month.plusMonths(1);
        }

        ReportService reports = new ReportService(
                simulation, sessions, revenue);

        System.out.println("Симуляция завершена!");
        System.out.println("Парковочных посещений: " + sessions.size());
        System.out.println("Сформировано чеков: " + receipts.size());
        System.out.println("Сформировано месячных счетов: " + invoices.size());
        System.out.println();

        Menu menu = new Menu(reports, scanner, invoices, receipts);
        menu.start();
        scanner.close();
    }
}