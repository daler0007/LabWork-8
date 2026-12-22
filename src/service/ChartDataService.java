
package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ChartDataService {

    private ReportService reportService;

    public ChartDataService(ReportService reportService) {
        this.reportService = reportService;
    }

    public List<Double> getDailyRevenueData(
            LocalDate startDate, int numberOfDays) {

        List<Double> revenueData = new ArrayList<>();

        for (int i = 0; i < numberOfDays; i++) {

            LocalDate date = startDate.plusDays(i);

            double revenue =
                    reportService.getRevenueForDay(date);

            revenueData.add(revenue);
        }

        return revenueData;
    }


    public List<Integer> getShortSessionsData(
            LocalDate startDate, int numberOfDays) {

        List<Integer> sessionsData = new ArrayList<>();

        for (int i = 0; i < numberOfDays; i++) {

            LocalDate date = startDate.plusDays(i);

            int sessions =
                    reportService.getShortSessionsCount(date);

            sessionsData.add(sessions);
        }

        return sessionsData;
    }


    public List<Double> getAverageOccupancyData(
            LocalDate startDate, int numberOfDays) {

        return new ArrayList<>();
    }
}
