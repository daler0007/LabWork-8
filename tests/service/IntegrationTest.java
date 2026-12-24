package service;

import model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class IntegrationTest {

    public static void main(String[] args) {

        List<Car> cars = new CarGenerator().generateCars(200);

        check(cars.stream()
                        .map(Car::getRegistrationNumber)
                        .distinct().count() == 200,
                "200 уникальных номеров");

        check(cars.stream().allMatch(
                        car -> car.getState() == CarState.IN_TRANSIT),
                "Все машины начинают в движении");

        Simulation simulation = new Simulation();
        simulation.run();

        var history = simulation.getOccupancyHistory();

        check(history.size() == 30 * 288,
                "8640 шагов симуляции");

        check(history.values().stream()
                        .allMatch(count -> count >= 0 && count <= 20),
                "Вместимость парковки не превышена");

        List<ParkingSession> sessions =
                new JournalSessionConverter()
                        .convert(simulation.getJournal());

        check(sessions.size() * 2
                        == simulation.getJournal().getEntries().size(),
                "Все въезды и выезды имеют пары");

        long occupiedMinutes = history.values().stream()
                .mapToLong(count -> count * 5L)
                .sum();

        long parkingMinutes = sessions.stream()
                .mapToLong(session ->
                        new BillingService().calculateParkingMinutes(
                                session.getEntryTime(),
                                session.getExitTime()))
                .sum();

        check(occupiedMinutes == parkingMinutes,
                "Журнал соответствует истории занятости");

        verifyBilling(simulation, sessions,
                new TariffService());

        TariffService customTariffs = new TariffService(List.of(
                new Tariff(LocalTime.of(0, 0), LocalTime.of(6, 0), 1),
                new Tariff(LocalTime.of(6, 0), LocalTime.of(9, 0), 0),
                new Tariff(LocalTime.of(9, 0), LocalTime.of(21, 0), 2),
                new Tariff(LocalTime.of(21, 0), LocalTime.of(0, 0), 3)
        ));

        LocalDate date = simulation.getStartDate();

        double amount = customTariffs.calculateAmount(
                date.atTime(20, 30),
                date.plusDays(1).atTime(0, 30));

        check(Math.round(amount * 100) == 630,
                "Гибкий тариф при переходе через полночь");

        verifyBilling(simulation, sessions, customTariffs);

        System.out.println("\nВсе интеграционные проверки пройдены!");
    }

    private static void verifyBilling(
            Simulation simulation,
            List<ParkingSession> sessions,
            TariffService tariffs) {

        BillingService billing = new BillingService(tariffs);

        long receiptCents = 0;

        for (ParkingSession session : sessions) {

            Receipt receipt = billing.createReceipt(
                    session.getRegistrationNumber(),
                    session.getEntryTime(),
                    session.getExitTime());

            if (receipt != null) {
                receiptCents += Math.round(receipt.getAmount() * 100);
            }
        }

        DailyRevenueService dailyService =
                new DailyRevenueService(billing);

        List<DailyRevenue> dailyRevenue =
                dailyService.calculateDailyRevenue(sessions);

        long dailyCents = dailyRevenue.stream()
                .mapToLong(revenue -> Math.round(revenue.getAmount() * 100))
                .sum();

        LocalDate date = simulation.getStartDate();

        List<MonthlyInvoice> invoices =
                new MonthlyBillingService(dailyService)
                        .createMonthlyInvoices(
                                sessions,
                                date.getYear(),
                                date.getMonthValue());

        long invoiceCents = invoices.stream()
                .mapToLong(invoice ->
                        Math.round(invoice.getTotalAmount() * 100))
                .sum();

        check(receiptCents == dailyCents
                        && dailyCents == invoiceCents,
                "Суммы чеков, доходов и месячных счетов совпадают");

        ReportService reports =
                new ReportService(simulation, sessions, dailyRevenue);

        check(reports.getAverageOccupiedPerDay().size() == 30,
                "Данные занятости за все 30 дней");

        check(reports.getOccupancyPercentPerDay().values().stream()
                        .allMatch(value -> value >= 0 && value <= 100),
                "Загруженность в диапазоне 0–100%");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }

        System.out.println("PASSED: " + message);
    }
}