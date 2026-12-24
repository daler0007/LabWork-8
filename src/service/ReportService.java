package service;

import model.DailyRevenue;
import model.ParkingSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.IntStream;

public class ReportService {

    private final ParkingSessionService sessionService;
    private final LocalDate startDate;
    private final int days;
    private final int capacity;

    private final Map<LocalDate, Long> dailyRevenue =
            new HashMap<>();

    private final Map<LocalDate, IntSummaryStatistics> occupancy =
            new HashMap<>();

    public ReportService(
            Simulation simulation,
            List<ParkingSession> sessions,
            List<DailyRevenue> revenueList) {

        this.sessionService = new ParkingSessionService(sessions);
        this.startDate = simulation.getStartDate();
        this.days = simulation.getDays();
        this.capacity = simulation.getCapacity();

        for (DailyRevenue revenue : revenueList) {
            dailyRevenue.merge(
                    revenue.getDate(),
                    Math.round(revenue.getAmount() * 100),
                    Long::sum);
        }

        simulation.getOccupancyHistory().forEach((time, count) ->
                occupancy.computeIfAbsent(
                        time.toLocalDate(),
                        date -> new IntSummaryStatistics()
                ).accept(count));
    }

    private LocalDate getDate(int day) {
        if (day < 1 || day > days) {
            throw new IllegalArgumentException(
                    "Некорректный номер дня");
        }

        return startDate.plusDays(day - 1);
    }

    public double getRevenueForDay(LocalDate date) {
        return dailyRevenue.getOrDefault(date, 0L) / 100.0;
    }

    public double getEarningsForDay(int day) {
        return getRevenueForDay(getDate(day));
    }

    private DoubleSummaryStatistics getRevenueStatistics(
            LocalDate date, int numberOfDays) {

        if (date == null || numberOfDays <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный период");
        }

        return IntStream.range(0, numberOfDays)
                .mapToDouble(i ->
                        getRevenueForDay(date.plusDays(i)))
                .summaryStatistics();
    }

    public double getMinimumDailyRevenue(
            LocalDate date, int numberOfDays) {

        return getRevenueStatistics(date, numberOfDays).getMin();
    }

    public double getAverageDailyRevenue(
            LocalDate date, int numberOfDays) {

        return getRevenueStatistics(date, numberOfDays).getAverage();
    }

    public double getMaximumDailyRevenue(
            LocalDate date, int numberOfDays) {

        return getRevenueStatistics(date, numberOfDays).getMax();
    }

    public double getMinEarnings() {
        return getMinimumDailyRevenue(startDate, days);
    }

    public double getAverageEarnings() {
        return getAverageDailyRevenue(startDate, days);
    }

    public double getMaxEarnings() {
        return getMaximumDailyRevenue(startDate, days);
    }

    public List<String> getTop10Cars() {
        List<String> result = new ArrayList<>();

        sessionService.getTop10CarsByMinutes()
                .forEach((number, minutes) ->
                        result.add(number + " — " + minutes + " мин."));

        return result;
    }

    public int getShortSessionsCount(LocalDate date) {
        return sessionService.getShortSessionsCount(date);
    }

    public List<LocalDate> getParkingDays(String registrationNumber) {
        return sessionService.getParkingDays(registrationNumber);
    }

    public Set<String> getCarsAtHour(int day, int hour) {
        return sessionService.getCarsAtHour(getDate(day), hour);
    }

    public Set<Integer> getDaysForCar(String registrationNumber) {
        Set<Integer> result = new TreeSet<>();

        for (LocalDate date : getParkingDays(registrationNumber)) {
            long day = ChronoUnit.DAYS.between(startDate, date) + 1;

            if (day >= 1 && day <= days) {
                result.add((int) day);
            }
        }

        return result;
    }

    public double getAverageOccupiedForDay(LocalDate date) {
        IntSummaryStatistics statistics = occupancy.get(date);

        return statistics == null ? 0 : statistics.getAverage();
    }

    public Map<Integer, Double> getAverageOccupiedPerDay() {
        Map<Integer, Double> result = new LinkedHashMap<>();

        for (int day = 1; day <= days; day++) {
            result.put(day, getAverageOccupiedForDay(getDate(day)));
        }

        return result;
    }

    public Map<Integer, Double> getOccupancyPercentPerDay() {
        Map<Integer, Double> result = new LinkedHashMap<>();

        getAverageOccupiedPerDay().forEach((day, average) ->
                result.put(day, average * 100.0 / capacity));

        return result;
    }

    public Map<Integer, Double> getEarningsPerDay() {
        Map<Integer, Double> result = new LinkedHashMap<>();

        for (int day = 1; day <= days; day++) {
            result.put(day, getEarningsForDay(day));
        }

        return result;
    }

    public Map<Integer, Integer> getShortStaysPerDay() {
        Map<Integer, Integer> result = new LinkedHashMap<>();

        for (int day = 1; day <= days; day++) {
            result.put(day, getShortSessionsCount(getDate(day)));
        }

        return result;
    }
}