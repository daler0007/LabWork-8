
package service;

import model.Receipt;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportService {

    private List<Receipt> receipts;

    public ReportService(List<Receipt> receipts) {

        if (receipts == null) {
            throw new IllegalArgumentException(
                    "Receipt list cannot be null");
        }

        this.receipts = receipts;
    }


    public double getRevenueForDay(LocalDate date) {

        try {

            if (date == null) {
                throw new IllegalArgumentException(
                        "Date cannot be null");
            }

            double revenue = 0;

            for (Receipt receipt : receipts) {

                if (receipt == null) {
                    continue;
                }

                if (receipt.getExitTime() != null
                        && receipt.getExitTime()
                        .toLocalDate().equals(date)) {

                    revenue += receipt.getAmount();
                }
            }

            return revenue;

        } catch (Exception e) {
            System.out.println(
                    "Error calculating daily revenue: "
                            + e.getMessage());

            return 0;
        }
    }


    public double getMinimumDailyRevenue(
            LocalDate startDate, int numberOfDays) {

        try {

            if (startDate == null || numberOfDays <= 0) {
                throw new IllegalArgumentException(
                        "Invalid date or number of days");
            }

            double minimum = Double.MAX_VALUE;

            for (int i = 0; i < numberOfDays; i++) {

                LocalDate date = startDate.plusDays(i);
                double revenue = getRevenueForDay(date);

                if (revenue < minimum) {
                    minimum = revenue;
                }
            }

            return minimum;

        } catch (Exception e) {
            System.out.println(
                    "Error calculating minimum revenue: "
                            + e.getMessage());

            return 0;
        }
    }


    public double getMaximumDailyRevenue(
            LocalDate startDate, int numberOfDays) {

        try {

            if (startDate == null || numberOfDays <= 0) {
                throw new IllegalArgumentException(
                        "Invalid date or number of days");
            }

            double maximum = 0;

            for (int i = 0; i < numberOfDays; i++) {

                LocalDate date = startDate.plusDays(i);
                double revenue = getRevenueForDay(date);

                if (revenue > maximum) {
                    maximum = revenue;
                }
            }

            return maximum;

        } catch (Exception e) {
            System.out.println(
                    "Error calculating maximum revenue: "
                            + e.getMessage());

            return 0;
        }
    }


    public double getAverageDailyRevenue(
            LocalDate startDate, int numberOfDays) {

        try {

            if (startDate == null || numberOfDays <= 0) {
                throw new IllegalArgumentException(
                        "Invalid date or number of days");
            }

            double totalRevenue = 0;

            for (int i = 0; i < numberOfDays; i++) {

                LocalDate date = startDate.plusDays(i);
                totalRevenue += getRevenueForDay(date);
            }

            return totalRevenue / numberOfDays;

        } catch (Exception e) {
            System.out.println(
                    "Error calculating average revenue: "
                            + e.getMessage());

            return 0;
        }
    }


    public List<String> getTop10Cars() {

        List<String> result = new ArrayList<>();

        try {

            List<String> carNumbers = new ArrayList<>();
            List<Long> parkingTimes = new ArrayList<>();

            for (Receipt receipt : receipts) {

                if (receipt == null
                        || receipt.getRegistrationNumber() == null) {
                    continue;
                }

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


            for (int i = 0; i < parkingTimes.size() && i < 10; i++) {

                result.add(carNumbers.get(i) + " - "
                        + parkingTimes.get(i) + " minutes");
            }

        } catch (Exception e) {
            System.out.println(
                    "Error creating top 10 report: "
                            + e.getMessage());
        }

        return result;
    }


    public int getShortSessionsCount(LocalDate date) {

        try {

            if (date == null) {
                throw new IllegalArgumentException(
                        "Date cannot be null");
            }

            int count = 0;

            for (Receipt receipt : receipts) {

                if (receipt == null
                        || receipt.getEntryTime() == null) {
                    continue;
                }

                if (receipt.getEntryTime().toLocalDate().equals(date)
                        && receipt.getParkingMinutes() < 30) {

                    count++;
                }
            }

            return count;

        } catch (Exception e) {
            System.out.println(
                    "Error counting short sessions: "
                            + e.getMessage());

            return 0;
        }
    }


    public List<LocalDate> getParkingDays(
            String registrationNumber) {

        List<LocalDate> days = new ArrayList<>();

        try {

            if (registrationNumber == null
                    || registrationNumber.isBlank()) {

                throw new IllegalArgumentException(
                        "Registration number cannot be empty");
            }

            for (Receipt receipt : receipts) {

                if (receipt == null
                        || receipt.getEntryTime() == null
                        || receipt.getRegistrationNumber() == null) {
                    continue;
                }

                if (receipt.getRegistrationNumber()
                        .equals(registrationNumber)) {

                    LocalDate date = receipt.getEntryTime()
                            .toLocalDate();

                    if (!days.contains(date)) {
                        days.add(date);
                    }
                }
            }

        } catch (Exception e) {
            System.out.println(
                    "Error getting parking days: "
                            + e.getMessage());
        }

        return days;
    }
}
