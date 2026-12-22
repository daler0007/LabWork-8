
package model;

public class MonthlyInvoice {

    private String registrationNumber;
    private int year;
    private int month;
    private int totalSessions;
    private long totalParkingMinutes;
    private double totalAmount;

    public MonthlyInvoice(
            String registrationNumber,
            int year,
            int month,
            int totalSessions,
            long totalParkingMinutes,
            double totalAmount) {

        this.registrationNumber = registrationNumber;
        this.year = year;
        this.month = month;
        this.totalSessions = totalSessions;
        this.totalParkingMinutes = totalParkingMinutes;
        this.totalAmount = totalAmount;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    public int getTotalSessions() {
        return totalSessions;
    }

    public long getTotalParkingMinutes() {
        return totalParkingMinutes;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    @Override
    public String toString() {
        return "Monthly Invoice" +
                "\nCar: " + registrationNumber +
                "\nMonth: " + month + "/" + year +
                "\nTotal sessions: " + totalSessions +
                "\nParking minutes: " + totalParkingMinutes +
                "\nTotal amount: $" + totalAmount;
    }
}
