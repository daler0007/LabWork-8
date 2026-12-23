package service;

import model.Car;
import model.CarState;
import model.Journal;
import model.ParkingLot;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class Simulation {
    private final List<Car> cars;
    private final ParkingLot parkingLot;
    private final Journal journal = new Journal();
    private final Random random = new Random();

    private final Map<LocalDateTime, Integer> occupancyHistory =
            new LinkedHashMap<>();

    private final LocalDate startDate;
    private final int days;
    private final int stepMinutes;
    private final double chance;

    private boolean started = false;

    public Simulation() {
        this(200, 20, 30, 5, 0.03, LocalDate.of(2026, 11, 1));
    }

    public Simulation(int carCount, int capacity, int days,
                      int stepMinutes, double chance, LocalDate startDate) {
        if (days <= 0 || stepMinutes <= 0
                || 1440 % stepMinutes != 0) {
            throw new IllegalArgumentException(
                    "Некорректные параметры симуляции");
        }
        if (!(chance >= 0 && chance <= 1)) {
            throw new IllegalArgumentException(
                    "Вероятность должна быть от 0 до 1");
        }
        this.cars = new CarGenerator().generateCars(carCount);
        this.parkingLot = new ParkingLot(capacity);
        this.days = days;
        this.stepMinutes = stepMinutes;
        this.chance = chance;
        this.startDate = Objects.requireNonNull(startDate);
    }

    public void run() {
        if (started) {
            throw new IllegalArgumentException("Симуляция уже запущена");
        }
        started = true;

        LocalDateTime time = startDate.atStartOfDay();
        LocalDateTime endTime = time.plusDays(days);

        while (time.isBefore(endTime)) {
            Collections.shuffle(cars, random);

            for (Car car : cars) {
                processCar(car, time);
            }
            occupancyHistory.put(time, parkingLot.getOccupiedCount());
            time = time.plusMinutes(stepMinutes);
        }
        for (Car car : parkingLot.getParkedCars()) {
            if (parkingLot.leave(car)) {
                journal.recordExit(car.getRegistrationNumber(), endTime);
            }
        }
    }

    private void processCar(Car car, LocalDateTime time) {
        if (random.nextDouble() >= chance) {
            return;
        }

        if (car.getState() == CarState.IN_TRANSIT) {
            if (parkingLot.park(car)) {
                journal.recordEntry(car.getRegistrationNumber(), time);
            }
        } else {
            if (parkingLot.leave(car)) {
                journal.recordExit(car.getRegistrationNumber(), time);
            }
        }
    }

    public Journal getJournal() {
        return journal;
    }

    public Map<LocalDateTime, Integer> getOccupancyHistory() {
        return Collections.unmodifiableMap(
                new LinkedHashMap<>(occupancyHistory));
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public int getDays() {
        return days;
    }

    public int getCapacity() {
        return parkingLot.getCapacity();
    }
}