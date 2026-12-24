
package service;

import java.time.LocalDateTime;

public class BillingServiceTest {

    public static void main(String[] args) {

        BillingService billingService = new BillingService();


        LocalDateTime entry1 = LocalDateTime.of(2026, 12, 22, 8, 0);
        LocalDateTime exit1 = LocalDateTime.of(2026, 12, 22, 10, 0);

        System.out.println("Test 1");
        System.out.println("Parking minutes: "
                + billingService.calculateParkingMinutes(entry1, exit1));
        System.out.println("Paid minutes: "
                + billingService.calculatePaidMinutes(entry1, exit1));
        System.out.println("Amount: $"
                + billingService.calculateAmount(entry1, exit1));


        LocalDateTime entry2 = LocalDateTime.of(2026, 12, 22, 22, 0);
        LocalDateTime exit2 = LocalDateTime.of(2026, 12, 23, 8, 0);

        System.out.println("\nTest 2");
        System.out.println("Parking minutes: "
                + billingService.calculateParkingMinutes(entry2, exit2));
        System.out.println("Paid minutes: "
                + billingService.calculatePaidMinutes(entry2, exit2));
        System.out.println("Amount: $"
                + billingService.calculateAmount(entry2, exit2));


        LocalDateTime entry3 = LocalDateTime.of(2026, 12, 22, 9, 0);
        LocalDateTime exit3 = LocalDateTime.of(2026, 12, 22, 9, 6);

        System.out.println("\nTest 3");
        System.out.println("Parking minutes: "
                + billingService.calculateParkingMinutes(entry3, exit3));
        System.out.println("Paid minutes: "
                + billingService.calculatePaidMinutes(entry3, exit3));
        System.out.println("Amount: $"
                + billingService.calculateAmount(entry3, exit3));
    }
}
