package service;

import model.Receipt;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

public class BillingService {
    private static final int MINIMUM_PARKING_MINUTES = 30;

    private final TariffService tariffService;

    public BillingService() {
        this(new TariffService());
    }

    public BillingService(TariffService tariffService) {
        this.tariffService = Objects.requireNonNull(tariffService);
    }

    private void validateTimes(LocalDateTime entryTime,
                               LocalDateTime exitTime) {
        if (entryTime == null || exitTime == null) {
            throw new IllegalArgumentException(
                    "Время парковки не может быть null");
        }

        if (exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException(
                    "Выезд не может быть раньше въезда");
        }
    }

    public long calculateParkingMinutes(LocalDateTime entryTime,
                                        LocalDateTime exitTime) {
        validateTimes(entryTime, exitTime);
        return Duration.between(entryTime, exitTime).toMinutes();
    }

    public long calculatePaidMinutes(LocalDateTime entryTime,
                                     LocalDateTime exitTime) {
        validateTimes(entryTime, exitTime);
        return tariffService.calculatePaidMinutes(entryTime, exitTime);
    }

    public double calculateAmount(LocalDateTime entryTime,
                                  LocalDateTime exitTime) {
        validateTimes(entryTime, exitTime);
        return tariffService.calculateAmount(entryTime, exitTime);
    }

    public Receipt createReceipt(String registrationNumber,
                                 LocalDateTime entryTime,
                                 LocalDateTime exitTime) {

        if (registrationNumber == null
                || registrationNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Номер автомобиля не может быть пустым");
        }

        long parkingMinutes =
                calculateParkingMinutes(entryTime, exitTime);

        if (parkingMinutes <= MINIMUM_PARKING_MINUTES) {
            return null;
        }

        double amount = calculateAmount(entryTime, exitTime);

        return new Receipt(
                registrationNumber,
                entryTime,
                exitTime,
                parkingMinutes,
                amount
        );
    }

    public Receipt createReceiptSafely(String registrationNumber,
                                       LocalDateTime entryTime,
                                       LocalDateTime exitTime) {
        try {
            return createReceipt(
                    registrationNumber, entryTime, exitTime);
        } catch (Exception e) {
            System.out.println(
                    "Ошибка расчёта оплаты: " + e.getMessage());
            return null;
        }
    }
}