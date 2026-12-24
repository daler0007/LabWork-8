package service;

import model.ParkingSession;
import model.Receipt;

import java.time.LocalDate;
import java.util.List;

public class ParkingServicesTest {

    public static void main(String[] args) {

        LocalDate date = LocalDate.of(2026, 12, 22);

        List<ParkingSession> sessions = List.of(
                new ParkingSession("CAR-001",
                        date.atTime(9, 0),
                        date.atTime(10, 0)),

                new ParkingSession("CAR-002",
                        date.atTime(10, 0),
                        date.atTime(10, 20)),

                new ParkingSession("CAR-001",
                        date.plusDays(1).atTime(9, 0),
                        date.plusDays(1).atTime(11, 0))
        );

        BillingService billingService = new BillingService();

        Receipt receipt = billingService.createReceipt(
                "CAR-001", date.atTime(9, 0), date.atTime(10, 0));

        check(receipt != null, "Создание чека");

        check(Math.abs(receipt.getAmount() - 1.20) < 0.001,
                "Стоимость парковки");

        check(billingService.createReceipt(
                        "CAR-002", date.atTime(10, 0),
                        date.atTime(10, 20)) == null,
                "Бесплатная парковка меньше 30 минут");

        check(billingService.createReceipt(
                        "CAR-003", date.atTime(10, 0),
                        date.atTime(10, 30)) == null,
                "Бесплатная парковка ровно 30 минут");

        Simulation simulation = new Simulation(
                3, 20, 2, 5, 0.03, date);

        DailyRevenueService dailyRevenueService =
                new DailyRevenueService(billingService);

        ReportService reports = new ReportService(
                simulation,
                sessions,
                dailyRevenueService.calculateDailyRevenue(sessions));

        check(Math.abs(reports.getRevenueForDay(date) - 1.20) < 0.001,
                "Дневной доход");

        check(reports.getTop10Cars().getFirst().contains("CAR-001"),
                "Топ автомобилей");

        check(reports.getParkingDays("CAR-001").size() == 2,
                "Дни посещения парковки");

        check(billingService.createReceiptSafely(
                        "CAR-003", date.atTime(12, 0),
                        date.atTime(10, 0)) == null,
                "Обработка некорректного времени");

        System.out.println("Все тесты ParkingServicesTest пройдены!");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }

        System.out.println("PASSED: " + message);
    }
}