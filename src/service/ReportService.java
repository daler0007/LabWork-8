
package service;

import model.Receipt;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportService {

    private List<Receipt> receipts;

    public ReportService(List<Receipt> receipts) {
        this.receipts = receipts;
    }


    public double getRevenueForDay(LocalDate date) {

        double revenue = 0;

        for (Receipt receipt : receipts) {

            if (receipt.getExitTime().toLocalDate().equals(date)) {
                revenue += receipt.getAmount();
            }
        }

        return revenue;
    }

    public double getMinimumDailyRevenue(
            LocalDate startDate, int numberOfDays) {

        double minimum = Double.MAX_VALUE;

        for (int i = 0; i < numberOfDays; i++) {

            LocalDate date = startDate.plusDays(i);
            double revenue = getRevenueForDay(date);

            if (revenue < minimum) {
                minimum = revenue;
            }
        }

        return minimum;
    }


    public double getMaximumDailyRevenue(
            LocalDate startDate, int numberOfDays) {

        double maximum = 0;

        for (int i = 0; i < numberOfDays; i++) {

            LocalDate date = startDate.plusDays(i);
            double revenue = getRevenueForDay(date);

            if (revenue > maximum) {
                maximum = revenue;
            }
        }

        return maximum;
    }


    public double getAverageDailyRevenue(
            LocalDate startDate, int numberOfDays) {

        if (numberOfDays <= 0) {
            return 0;
        }

        double totalRevenue = 0;

        for (int i = 0; i < numberOfDays; i++) {

            LocalDate date = startDate.plusDays(i);
            totalRevenue += getRevenueForDay(date);
        }

        return totalRevenue / numberOfDays;
    }


    public List<String> getTop10Cars() {

        List<String> carNumbers = new ArrayList<>();
        List<Long> parkingTimes = new ArrayList<>();

        for (Receipt receipt : receipts) {

            String number = receipt.getRegistrationNumber();
            int index = carNumbers.indexOf(number);

            if (index == -1) {
                carNumbers.add(number);
                parkingTimes.add(receipt.getParkingMinutes());
            } else {

                long newTime = parkingTimes.get(index)
                        + receipt.getParkingMinutes();

                parkingTimes.set(index, newTime);
            }
        }


        for (int i = 0; i < parkingTimes.size(); i++) {

            for (int j = i + 1; j < parkingTimes.size(); j++) {

                if (parkingTimes.get(j) > parkingTimes.get(i)) {

                    long tempTime = parkingTimes.get(i);
                    parkingTimes.set(i, parkingTimes.get(j));
                    parkingTimes.set(j, tempTime);

                    String tempNumber = carNumbers.get(i);
                    carNumbers.set(i, carNumbers.get(j));
                    carNumbers.set(j, tempNumber);
                }
            }
        }

        List<String> result = new ArrayList<>();

        for (int i = 0; i < parkingTimes.size() && i < 10; i++) {

            result.add(carNumbers.get(i) + " - "
                    + parkingTimes.get(i) + " minutes");
        }

        return result;
    }


    public int getShortSessionsCount(LocalDate date) {

        int count = 0;

        for (Receipt receipt : receipts) {

            if (receipt.getEntryTime().toLocalDate().equals(date)
                    && receipt.getParkingMinutes() < 30) {

                count++;
            }
        }

        return count;
    }


    public List<LocalDate> getParkingDays(
            String registrationNumber) {

        List<LocalDate> days = new ArrayList<>();

        for (Receipt receipt : receipts) {

            if (receipt.getRegistrationNumber()
                    .equals(registrationNumber)) {

                LocalDate date = receipt.getEntryTime().toLocalDate();

                if (!days.contains(date)) {
                    days.add(date);
                }
            }
        }

        return days;
    }
}
