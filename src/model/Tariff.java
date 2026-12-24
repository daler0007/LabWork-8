package model;

import java.time.LocalTime;
import java.util.Objects;

public class Tariff {
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final int centsPerMinute;

    public Tariff(LocalTime startTime, LocalTime endTime, int centsPerMinute) {
        this.startTime = Objects.requireNonNull(startTime);
        this.endTime = Objects.requireNonNull(endTime);

        if (startTime.equals(endTime)) {
            throw new IllegalArgumentException("Начало и конец тарифа не должны совпадать");
        }
        if (centsPerMinute < 0) {
            throw new IllegalArgumentException("Стоимость не может быть отрицательной");
        }
        this.centsPerMinute = centsPerMinute;
    }

    public boolean contains(LocalTime time) {
        if (startTime.isBefore(endTime)) {
            return !time.isBefore(startTime)
                    && time.isBefore(endTime);
        }
        return !time.isBefore(startTime) || time.isBefore(endTime);
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getCentsPerMinute() {
        return centsPerMinute;
    }
}
