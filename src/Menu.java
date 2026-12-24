import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class Menu {

    private ReportService reports;
    private Scanner scanner;

    public Menu(ReportService reports) {
        this.reports = reports;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean work = true;
        while (work) {
            printMenu();
            int choice = readNumber("Ваш выбор", 0, 10);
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
                Canvas.show("Среднее число занятых мест по дням",
                        reports.getAverageOccupiedPerDay());
            } else if (choice == 9) {
                Canvas.show("Заработок по дням ($)",
                        reports.getEarningsPerDay());
            } else if (choice == 10) {
                Map<Integer, Integer> shortStays = reports.getShortStaysPerDay();
                Map<Integer, Double> forChart = new HashMap<>();
                for (int day : shortStays.keySet()) {
                    forChart.put(day, (double) shortStays.get(day));
                }
                Canvas.show("Машины, стоявшие меньше 30 минут", forChart);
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
        Map<String, Integer> top = reports.getTop10Cars();
        System.out.println("10 машин, стоявших дольше всех:");
        int place = 1;
        for (String plate : top.keySet()) {
            int minutes = top.get(plate);
            System.out.println(place + ". " + plate + " - " + minutes / 60 + " ч " + minutes % 60 + " мин");
            place++;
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
        int day = readNumber("Введите день (1-" + Config.DAYS + ")", 1, Config.DAYS);
        int hour = readNumber("Введите час (0-23)", 0, 23);
        Set<String> cars = reports.getCarsAtHour(day, hour);

        System.out.println("Машин на парковке: " + cars.size());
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
}
