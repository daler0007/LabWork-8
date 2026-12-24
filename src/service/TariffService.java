package service;

import model.Tariff;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class TariffService {
    private final List<Tariff> tariffs;
    private final int[] minuteRates = new int[1440];

    public TariffService() {
        this(List.of(
                new Tariff(LocalTime.of(9, 0),
                        LocalTime.of(21, 0), 2),
                new Tariff(LocalTime.of(21, 0),
                        LocalTime.of(9, 0), 0)
        ));
    }

    public TariffService(List<Tariff> tariffs) {
        this.tariffs = List.copyOf(tariffs);
        validateTariffs();
    }

    private void validateTariffs() {
        for (Tariff tariff : tariffs) {
            if (!isMinuteAligned(tariff.getStartTime())
                    || !isMinuteAligned(tariff.getEndTime())) {
                throw new IllegalArgumentException(
                        "Время тарифа должно быть задано в минутах");
            }
        }

        for (int minute = 0; minute < minuteRates.length; minute++) {
            LocalTime time = LocalTime.MIDNIGHT.plusMinutes(minute);
            int matches = 0;

            for (Tariff tariff : tariffs) {
                if (tariff.contains(time)) {
                    minuteRates[minute] = tariff.getCentsPerMinute();
                    matches++;
                }
            }

            if (matches != 1) {
                throw new IllegalArgumentException(
                        "Тарифы должны покрывать сутки без пересечений");
            }
        }
    }

    private boolean isMinuteAligned(LocalTime time) {
        return time.getSecond() == 0 && time.getNano() == 0;
    }

    public double calculateAmount(LocalDateTime entryTime,
                                  LocalDateTime exitTime) {
        Objects.requireNonNull(entryTime);
        Objects.requireNonNull(exitTime);

        if (exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException(
                    "Выезд не может быть раньше въезда");
        }

        if (!isMinuteAligned(entryTime.toLocalTime())
                || !isMinuteAligned(exitTime.toLocalTime())) {
            throw new IllegalArgumentException(
                    "Время парковки должно быть задано в минутах");
        }

        long totalCents = 0;
        LocalDateTime current = entryTime;

        while (current.isBefore(exitTime)) {
            int minute = current.getHour() * 60 + current.getMinute();

            totalCents += minuteRates[minute];
            current = current.plusMinutes(1);
        }

        return totalCents / 100.0;
    }
    public long calculatePaidMinutes(LocalDateTime entryTime,
                                     LocalDateTime exitTime) {
        Objects.requireNonNull(entryTime);
        Objects.requireNonNull(exitTime);

        if (exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException(
                    "Выезд не может быть раньше въезда");
        }

        if (!isMinuteAligned(entryTime.toLocalTime())
                || !isMinuteAligned(exitTime.toLocalTime())) {
            throw new IllegalArgumentException(
                    "Время парковки должно быть задано в минутах");
        }

        long paidMinutes = 0;
        LocalDateTime current = entryTime;

        while (current.isBefore(exitTime)) {
            int minute = current.getHour() * 60
                    + current.getMinute();

            if (minuteRates[minute] > 0) {
                paidMinutes++;
            }

            current = current.plusMinutes(1);
        }

        return paidMinutes;
    }

    public List<Tariff> getTariffs() {
        return tariffs;
    }
}