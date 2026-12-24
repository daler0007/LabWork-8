
package service;

import model.Receipt;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ParkingServicesTest {

    public static void main(String[] args) {

        BillingService billingService = new BillingService();

        List<Receipt> receipts = new ArrayList<>();


        System.out.println("TEST 1: Create receipt");

        Receipt receipt1 = billingService.createReceiptSafely(
                "CAR-001",
                LocalDateTime.of(2026, 12, 22, 9, 0),
                LocalDateTime.of(2026, 12, 22, 10, 0)
        );

        if (receipt1 != null) {
            receipts.add(receipt1);
            System.out.println("PASSED");
        } else {
            System.out.println("FAILED");
        }


        System.out.println("\nTEST 2: Short parking");

        Receipt receipt2 = billingService.createReceiptSafely(
                "CAR-002",
                LocalDateTime.of(2026, 12, 22, 10, 0),
                LocalDateTime.of(2026, 12, 22, 10, 20)
        );

        if (receipt2 == null) {
            System.out.println("PASSED");
        } else {
            System.out.println("FAILED");
        }


        Receipt receipt3 = billingService.createReceiptSafely(
                "CAR-001",
                LocalDateTime.of(2026, 12, 23, 9, 0),
                LocalDateTime.of(2026, 12, 23, 11, 0)
        );

        if (receipt3 != null) {
            receipts.add(receipt3);
        }


        ReportService reportService = new ReportService(receipts);


        System.out.println("\nTEST 4: Daily revenue");

        double revenue = reportService.getRevenueForDay(
                LocalDate.of(2026, 12, 22)
        );

        System.out.println("Revenue: $" + revenue);

        if (Math.abs(revenue - 1.20) < 0.001) {
            System.out.println("PASSED");
        } else {
            System.out.println("FAILED");
        }


        System.out.println("\nTEST 5: Top cars");

        List<String> topCars = reportService.getTop10Cars();

        for (String car : topCars) {
            System.out.println(car);
        }

        if (!topCars.isEmpty()
                && topCars.get(0).contains("CAR-001")) {
            System.out.println("PASSED");
        } else {
            System.out.println("FAILED");
        }


        System.out.println("\nTEST 6: Parking days");

        List<LocalDate> parkingDays =
                reportService.getParkingDays("CAR-001");

        for (LocalDate day : parkingDays) {
            System.out.println(day);
        }

        if (parkingDays.size() == 2) {
            System.out.println("PASSED");
        } else {
            System.out.println("FAILED");
        }


        System.out.println("\nTEST 7: Invalid time");

        Receipt invalidReceipt = billingService.createReceiptSafely(
                "CAR-003",
                LocalDateTime.of(2026, 12, 22, 12, 0),
                LocalDateTime.of(2026, 12, 22, 10, 0)
        );

        if (invalidReceipt == null) {
            System.out.println("PASSED");
        } else {
            System.out.println("FAILED");
        }
    }
}
