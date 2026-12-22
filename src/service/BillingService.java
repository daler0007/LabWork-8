
package service;

import model.Receipt;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class BillingService {

    private static final double PRICE_PER_PERIOD = 0.10;
    private static final int PERIOD_MINUTES = 5;
    private static final int MINIMUM_PARKING_MINUTES = 30;


    public long calculateParkingMinutes(
            LocalDateTime entryTime,
            LocalDateTime exitTime) {

        if (entryTime == null || exitTime == null) {
            throw new IllegalArgumentException(
                    "Parking times cannot be null");
        }

        if (exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException(
                    "Exit time cannot be before entry time");
        }

        long totalMinutes = 0;
        LocalDateTime current = entryTime;

        while (current.toLocalDate().isBefore(exitTime.toLocalDate())) {

            totalMinutes += (24 - current.getHour()) * 60
                    - current.getMinute();

            current = current.toLocalDate()
                    .plusDays(1).atStartOfDay();
        }

        totalMinutes += (exitTime.getHour() - current.getHour()) * 60
                + exitTime.getMinute() - current.getMinute();

        return totalMinutes;
    }


    public long calculatePaidMinutes(
            LocalDateTime entryTime,
            LocalDateTime exitTime) {

        if (entryTime == null || exitTime == null) {
            throw new IllegalArgumentException(
                    "Parking times cannot be null");
        }

        if (exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException(
                    "Exit time cannot be before entry time");
        }

        long paidMinutes = 0;
        LocalDate date = entryTime.toLocalDate();

        while (!date.isAfter(exitTime.toLocalDate())) {

            LocalDateTime paidStart = date.atTime(9, 0);
            LocalDateTime paidEnd = date.atTime(21, 0);

            LocalDateTime start = paidStart;
            LocalDateTime end = paidEnd;

            if (entryTime.isAfter(paidStart)) {
                start = entryTime;
            }

            if (exitTime.isBefore(paidEnd)) {
                end = exitTime;
            }

            if (end.isAfter(start)) {

                long startMinutes = start.getHour() * 60
                        + start.getMinute();

                long endMinutes = end.getHour() * 60
                        + end.getMinute();

                paidMinutes += endMinutes - startMinutes;
            }

            date = date.plusDays(1);
        }

        return paidMinutes;
    }


    public double calculateAmount(
            LocalDateTime entryTime,
            LocalDateTime exitTime) {

        long paidMinutes = calculatePaidMinutes(
                entryTime, exitTime);

        long periods = (paidMinutes + PERIOD_MINUTES - 1)
                / PERIOD_MINUTES;

        double amount = periods * PRICE_PER_PERIOD;

        return Math.round(amount * 100.0) / 100.0;
    }


    public Receipt createReceipt(
            String registrationNumber,
            LocalDateTime entryTime,
            LocalDateTime exitTime) {

        if (registrationNumber == null
                || registrationNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Registration number cannot be empty");
        }

        long parkingMinutes = calculateParkingMinutes(
                entryTime, exitTime);

        if (parkingMinutes <= MINIMUM_PARKING_MINUTES) {
            return null;
        }

        double amount = calculateAmount(entryTime, exitTime);

        return new Receipt(
                registrationNumber,
                entryTime,
                exitTime,
                parkingMinutes,
                amount
        );
    }


    public Receipt createReceiptSafely(
            String registrationNumber,
            LocalDateTime entryTime,
            LocalDateTime exitTime) {

        try {
            return createReceipt(
                    registrationNumber,
                    entryTime,
                    exitTime);

        } catch (IllegalArgumentException e) {
            System.out.println(
                    "Billing error: " + e.getMessage());

        } catch (Exception e) {
            System.out.println(
                    "Unexpected error: " + e.getMessage());
        }

        return null;
    }
}
