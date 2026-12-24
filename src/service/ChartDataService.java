
package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ChartDataService {

    private ReportService reportService;

    public ChartDataService(ReportService reportService) {

        if (reportService == null) {
            throw new IllegalArgumentException(
                    "ReportService cannot be null");
        }

        this.reportService = reportService;
    }


    public List<Double> getDailyRevenueData(
            LocalDate startDate, int numberOfDays) {

        List<Double> revenueData = new ArrayList<>();

        try {

            if (startDate == null || numberOfDays <= 0) {
                throw new IllegalArgumentException(
                        "Invalid date or number of days");
            }

            for (int i = 0; i < numberOfDays; i++) {

                LocalDate date = startDate.plusDays(i);

                double revenue =
                        reportService.getRevenueForDay(date);

                revenueData.add(revenue);
            }

        } catch (Exception e) {

            System.out.println(
                    "Error creating revenue chart: "
                            + e.getMessage());
        }

        return revenueData;
    }


    public List<Integer> getShortSessionsData(
            LocalDate startDate, int numberOfDays) {

        List<Integer> sessionsData = new ArrayList<>();

        try {

            if (startDate == null || numberOfDays <= 0) {
                throw new IllegalArgumentException(
                        "Invalid date or number of days");
            }

            for (int i = 0; i < numberOfDays; i++) {

                LocalDate date = startDate.plusDays(i);

                int sessions =
                        reportService.getShortSessionsCount(date);

                sessionsData.add(sessions);
            }

        } catch (Exception e) {

            System.out.println(
                    "Error creating short sessions chart: "
                            + e.getMessage());
        }

        return sessionsData;
    }

    public List<Double> getAverageOccupancyData(
            LocalDate startDate, int numberOfDays) {

        List<Double> result = new ArrayList<>();

        if (startDate == null || numberOfDays <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный период");
        }

        for (int i = 0; i < numberOfDays; i++) {
            LocalDate date = startDate.plusDays(i);

            result.add(reportService.getAverageOccupiedForDay(date));
        }

        return result;
    }
}
