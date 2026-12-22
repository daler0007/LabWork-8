
package model;

import java.time.LocalDate;

public class DailyRevenue {

    private LocalDate date;
    private double amount;

    public DailyRevenue(LocalDate date, double amount) {
        this.date = date;
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getAmount() {
        return amount;
    }

    public void addAmount(double amount) {
        this.amount += amount;
        this.amount = Math.round(this.amount * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return date + " - $" + amount;
    }
}
