
package service;

import model.MonthlyInvoice;
import model.ParkingSession;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MonthlyBillingTest {

    public static void main(String[] args) {

        List<ParkingSession> sessions = new ArrayList<>();

        sessions.add(new ParkingSession(
                "TEST-123",
                LocalDateTime.of(2026, 12, 31, 20, 0),
                LocalDateTime.of(2027, 1, 1, 10, 0)
        ));

        ParkingSessionService parkingSessionService =
                new ParkingSessionService(sessions);

        MonthlyBillingService monthlyBillingService =
                new MonthlyBillingService();

        System.out.println("DECEMBER INVOICE:");

        List<MonthlyInvoice> december =
                monthlyBillingService.createMonthlyInvoices(
                        sessions, 2026, 12);

        for (MonthlyInvoice invoice : december) {
            System.out.println(invoice);
        }

        System.out.println("\nJANUARY INVOICE:");

        List<MonthlyInvoice> january =
                monthlyBillingService.createMonthlyInvoices(
                        sessions, 2027, 1);

        for (MonthlyInvoice invoice : january) {
            System.out.println(invoice);
        }
    }
}
