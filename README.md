# LabWork-8 — Симулятор парковки

## Параметры

- 200 автомобилей.
- 20 парковочных мест.
- 30 дней симуляции.
- Шаг симуляции — 5 минут.
- Вероятность изменения состояния — 3%.

## Функциональность

- Журнал въездов и выездов.
- Расчёт оплаты и формирование чеков.
- Месячные счета.
- Семь статистических отчётов.
- Три гистограммы с использованием Canvas.java.
- Консольное меню.

## Бонусное задание

Гибкая настройка тарифных интервалов и стоимости парковки.

## Запуск

Java 21.

    mkdir -p out/main
    javac -encoding UTF-8 -d out/main $(find src -name '*.java')
    java -cp out/main Main

## Тестирование

    mkdir -p out/test
    javac -encoding UTF-8 -cp out/main -d out/test $(find tests -name '*.java')
    java -cp out/main:out/test service.IntegrationTest