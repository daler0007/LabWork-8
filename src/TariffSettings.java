import model.Tariff;
import service.TariffService;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TariffSettings {

    public static TariffService configure(Scanner scanner) {

        while (true) {
            System.out.println("========== ТАРИФЫ ==========");
            System.out.println("1 - Стандартные тарифы");
            System.out.println("2 - Настроить свои тарифы");

            int choice = readNumber(scanner, "Ваш выбор", 1, 2);

            if (choice == 1) {
                return new TariffService();
            }

            List<Tariff> tariffs = new ArrayList<>();

            int count = readNumber(scanner,
                    "Количество тарифных интервалов", 2, 1440);

            try {
                for (int i = 1; i <= count; i++) {

                    System.out.println("\nТариф №" + i);

                    LocalTime start = readTime(
                            scanner, "Начало тарифа");

                    LocalTime end = readTime(
                            scanner, "Конец тарифа");

                    int price = readNumber(scanner,
                            "Стоимость минуты в центах",
                            0, Integer.MAX_VALUE);

                    tariffs.add(new Tariff(start, end, price));
                }

                TariffService service = new TariffService(tariffs);

                System.out.println("Тарифы успешно настроены!");

                return service;

            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
                System.out.println("Повторите настройку тарифов.");
            }
        }
    }

    private static LocalTime readTime(Scanner scanner, String message) {
        while (true) {

            System.out.print(message + " (HH:mm): ");

            try {
                return LocalTime.parse(scanner.nextLine().trim());

            } catch (DateTimeParseException e) {
                System.out.println("Введите время в формате HH:mm.");
            }
        }
    }

    private static int readNumber(
            Scanner scanner, String message, int min, int max) {

        while (true) {

            System.out.print(message + ": ");

            try {
                int number = Integer.parseInt(scanner.nextLine().trim());

                if (number >= min && number <= max) {
                    return number;
                }

            } catch (NumberFormatException e) {
                // Повторяем ввод
            }

            System.out.println("Введите целое число от "
                    + min + " до " + max);
        }
    }
}