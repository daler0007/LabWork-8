import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import service.ReportService;
import model.MonthlyInvoice;
import model.Receipt;

import java.util.List;

public class Menu {

    private final ReportService reports;
    private final Scanner scanner;
    private final List<MonthlyInvoice> invoices;
    private final List<Receipt> receipts;

    public Menu(ReportService reports,
                Scanner scanner,
                List<MonthlyInvoice> invoices,
                List<Receipt> receipts) {

        this.reports = reports;
        this.scanner = scanner;
        this.invoices = List.copyOf(invoices);
        this.receipts = List.copyOf(receipts);
    }

    public void start() {
        boolean work = true;
        while (work) {
            printMenu();
            int choice = readNumber("Ваш выбор", 0, 12);
            System.out.println();

            if (choice == 0) {
                System.out.println("Программа завершена.");
                work = false;
            } else if (choice == 1) {
                showEarningsForDay();
            } else if (choice == 2) {
                showEarningsStatistics();
            } else if (choice == 3) {
                showTopCars();
            } else if (choice == 4) {
                showShortStays();
            } else if (choice == 5) {
                showOccupancy();
            } else if (choice == 6) {
                showCarsAtHour();
            } else if (choice == 7) {
                showDaysOfCar();
            } else if (choice == 8) {
                Histogram.show("Среднее число занятых мест по дням",
                        reports.getAverageOccupiedPerDay());
            } else if (choice == 9) {
                Histogram.show("Заработок по дням ($)",
                        reports.getEarningsPerDay());
            } else if (choice == 10) {
                Map<Integer, Integer> shortStays = reports.getShortStaysPerDay();
                Map<Integer, Double> forChart = new HashMap<>();
                for (int day : shortStays.keySet()) {
                    forChart.put(day, (double) shortStays.get(day));
                }
                Histogram.show("Машины, стоявшие меньше 30 минут", forChart);
            } else if (choice == 11) {
                showMonthlyInvoices();
            } else if (choice == 12) {
                showReceipts();
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("========== МЕНЮ ==========");
        System.out.println("1  - Заработок за один день");
        System.out.println("2  - Заработок: минимум, среднее, максимум");
        System.out.println("3  - 10 машин, стоявших дольше всех");
        System.out.println("4  - Сколько машин в день стояло меньше 30 минут");
        System.out.println("5  - Средняя загруженность парковки по дням");
        System.out.println("6  - Машины на парковке в определённый день и час");
        System.out.println("7  - В какие дни машина была на парковке");
        System.out.println("8  - Гистограмма: занятые места по дням");
        System.out.println("9  - Гистограмма: заработок по дням");
        System.out.println("10 - Гистограмма: машины меньше 30 минут по дням");
        System.out.println("11 - Просмотр месячных счетов");
        System.out.println("12 - Просмотр чеков автомобиля");
        System.out.println("0  - Выход");
    }

    private void showEarningsForDay() {
        int day = readNumber("Введите день (1-" + Config.DAYS + ")", 1, Config.DAYS);
        double money = reports.getEarningsForDay(day);
        System.out.println("Заработок за день " + day + ": " + formatMoney(money));
    }

    private void showEarningsStatistics() {
        System.out.println("Минимум за день:  " + formatMoney(reports.getMinEarnings()));
        System.out.println("Среднее за день:  " + formatMoney(reports.getAverageEarnings()));
        System.out.println("Максимум за день: " + formatMoney(reports.getMaxEarnings()));
    }

    private void showTopCars() {
        var top = reports.getTop10Cars();

        if (top.isEmpty()) {
            System.out.println("Нет данных о парковке.");
            return;
        }

        System.out.println("Топ-10 автомобилей:");

        for (int i = 0; i < top.size(); i++) {
            System.out.println((i + 1) + ". " + top.get(i));
        }
    }

    private void showShortStays() {
        Map<Integer, Integer> map = reports.getShortStaysPerDay();
        for (int day = 1; day <= Config.DAYS; day++) {
            System.out.println("День " + day + ": " + map.get(day));
        }
    }

    private void showOccupancy() {
        Map<Integer, Double> map = reports.getOccupancyPercentPerDay();
        for (int day = 1; day <= Config.DAYS; day++) {
            System.out.println("День " + day + ": " + String.format("%.1f", map.get(day)) + "%");
        }
    }

    private void showCarsAtHour() {
        int day = readNumber("Введите день", 1, Config.DAYS);

        int hour = readNumber(
                "Введите час (0-23), 24 — весь день", 0, 24);

        Set<String> cars = new java.util.TreeSet<>();

        if (hour == 24) {
            for (int h = 0; h < 24; h++) {
                cars.addAll(reports.getCarsAtHour(day, h));
            }

            System.out.println("Машин за весь день: " + cars.size());
        } else {
            cars.addAll(reports.getCarsAtHour(day, hour));

            System.out.println("Машин за указанный час: " + cars.size());
        }

        for (String plate : cars) {
            System.out.println(plate);
        }
    }

    private void showDaysOfCar() {
        System.out.print("Введите номер машины: ");
        String plate = scanner.nextLine().trim().toUpperCase();
        Set<Integer> days = reports.getDaysForCar(plate);

        if (days.isEmpty()) {
            System.out.println("Эта машина на парковке не была (или такого номера нет).");
        } else {
            System.out.println("Машина " + plate + " была на парковке в дни: " + days);
        }
    }

    private int readNumber(String text, int min, int max) {
        while (true) {
            System.out.print(text + ": ");
            String line = scanner.nextLine();
            try {
                int number = Integer.parseInt(line.trim());
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
            }
            System.out.println("Ошибка! Введите целое число от " + min + " до " + max);
        }
    }

    private String formatMoney(double money) {
        return String.format("%.2f", money) + " $";
    }

    private void showMonthlyInvoices() {
        System.out.print("Введите номер машины (Enter — все счета): ");

        String number = scanner.nextLine().trim();

        boolean found = false;

        for (MonthlyInvoice invoice : invoices) {
            if (number.isEmpty()
                    || invoice.getRegistrationNumber().equalsIgnoreCase(number)) {

                System.out.printf(
                        "%s | %02d.%d | Посещений: %d | Время: %d мин. | К оплате: %s%n",
                        invoice.getRegistrationNumber(),
                        invoice.getMonth(),
                        invoice.getYear(),
                        invoice.getTotalSessions(),
                        invoice.getTotalParkingMinutes(),
                        formatMoney(invoice.getTotalAmount()));

                found = true;
            }
        }

        if (!found) {
            System.out.println("Счета не найдены.");
        }
    }

    private void showReceipts() {
        System.out.print("Введите номер машины: ");
        String number = scanner.nextLine().trim();

        boolean found = false;

        for (Receipt receipt : receipts) {
            if (receipt.getRegistrationNumber().equalsIgnoreCase(number)) {

                System.out.printf(
                        "%s | Въезд: %s | Выезд: %s | %d мин. | %s%n",
                        receipt.getRegistrationNumber(),
                        receipt.getEntryTime(),
                        receipt.getExitTime(),
                        receipt.getParkingMinutes(),
                        formatMoney(receipt.getAmount()));

                found = true;
            }
        }

        if (!found) {
            System.out.println("Чеки не найдены.");
        }
    }
}
