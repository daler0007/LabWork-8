package model;

import java.time.LocalDateTime;

public class Receipt {
    private String registrationNumber;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private long parkingMinutes;
    private double amount;

    public Receipt(String registrationNumber,
                   LocalDateTime entryTime,
                   LocalDateTime exitTime,
                   long parkingMinutes,
                   double amount) {
        this.registrationNumber = registrationNumber;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.parkingMinutes = parkingMinutes;
        this.amount = amount;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public long getParkingMinutes() {
        return parkingMinutes;
    }

    public double getAmount() {
        return amount;
    }
}