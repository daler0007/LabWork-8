
package service;

import model.Receipt;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReportServiceTest {

    public static void main(String[] args) {

        List<Receipt> receipts = new ArrayList<>();


        receipts.add(new Receipt(
                "CAR-001",
                LocalDateTime.of(2026, 12, 22, 9, 0),
                LocalDateTime.of(2026, 12, 22, 10, 0),
                60,
                1.20
        ));

        receipts.add(new Receipt(
                "CAR-002",
                LocalDateTime.of(2026, 12, 22, 10, 0),
                LocalDateTime.of(2026, 12, 22, 12, 0),
                120,
                2.40
        ));

        receipts.add(new Receipt(
                "CAR-001",
                LocalDateTime.of(2026, 12, 23, 9, 0),
                LocalDateTime.of(2026, 12, 23, 11, 0),
                120,
                2.40
        ));

        ReportService reportService = new ReportService(receipts);


        System.out.println("Revenue:");
        System.out.println(
                reportService.getRevenueForDay(
                        LocalDate.of(2026, 12, 22)
                )
        );


        System.out.println("Minimum revenue:");
        System.out.println(
                reportService.getMinimumDailyRevenue(
                        LocalDate.of(2026, 12, 22), 2
                )
        );


        System.out.println("Maximum revenue:");
        System.out.println(
                reportService.getMaximumDailyRevenue(
                        LocalDate.of(2026, 12, 22), 2
                )
        );


        System.out.println("Average revenue:");
        System.out.println(
                reportService.getAverageDailyRevenue(
                        LocalDate.of(2026, 12, 22), 2
                )
        );


        System.out.println("Top cars:");
        List<String> topCars = reportService.getTop10Cars();

        for (String car : topCars) {
            System.out.println(car);
        }


        System.out.println("Short sessions:");
        System.out.println(
                reportService.getShortSessionsCount(
                        LocalDate.of(2026, 12, 22)
                )
        );


        System.out.println("Parking days:");
        List<LocalDate> days =
                reportService.getParkingDays("CAR-001");

        for (LocalDate day : days) {
            System.out.println(day);
        }
    }
}
