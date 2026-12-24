package service;

import model.ParkingSession;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class ReportServiceTest {

    public static void main(String[] args) {

        LocalDate date = LocalDate.of(2026, 12, 22);
        LocalDate nextDay = date.plusDays(1);

        List<ParkingSession> sessions = List.of(
                new ParkingSession("CAR-001",
                        date.atTime(9, 0),
                        date.atTime(10, 0)),

                new ParkingSession("CAR-002",
                        date.atTime(10, 0),
                        date.atTime(12, 0)),

                new ParkingSession("CAR-001",
                        nextDay.atTime(9, 0),
                        nextDay.atTime(11, 0)),

                new ParkingSession("CAR-003",
                        date.atTime(8, 0),
                        date.atTime(8, 10)),

                new ParkingSession("CAR-003",
                        date.atTime(13, 0),
                        date.atTime(13, 15)),

                new ParkingSession("CAR-004",
                        date.atTime(14, 0),
                        date.atTime(14, 30)),

                new ParkingSession("CAR-005",
                        date.atTime(23, 50),
                        nextDay.atTime(0, 10))
        );

        Simulation simulation = new Simulation(
                5, 20, 2, 5, 0.03, date);

        DailyRevenueService revenueService =
                new DailyRevenueService();

        ReportService reports = new ReportService(
                simulation,
                sessions,
                revenueService.calculateDailyRevenue(sessions));

        checkAmount(reports.getRevenueForDay(date), 3.60);
        checkAmount(reports.getMinEarnings(), 2.40);
        checkAmount(reports.getMaxEarnings(), 3.60);
        checkAmount(reports.getAverageEarnings(), 3.00);

        check(reports.getShortSessionsCount(date) == 2,
                "Короткие посещения первого дня");

        check(reports.getShortSessionsCount(nextDay) == 1,
                "Короткие посещения второго дня");

        check(reports.getParkingDays("CAR-005")
                        .equals(List.of(date, nextDay)),
                "Парковка через полночь");

        check(reports.getCarsAtHour(2, 0)
                        .equals(Set.of("CAR-005")),
                "Автомобили в заданный час");

        check(reports.getTop10Cars().getFirst()
                        .startsWith("CAR-001"),
                "Топ автомобилей");

        System.out.println("Все тесты ReportService пройдены!");
    }

    private static void checkAmount(double actual, double expected) {
        check(Math.abs(actual - expected) < 0.0001,
                "Ожидалось " + expected + ", получено " + actual);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}