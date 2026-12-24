import kz.attractor.java.Canvas;

import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class Histogram {

    public static void show(String title, Map<Integer, Double> data) {

        Map<Integer, Double> sortedData = new TreeMap<>(data);

        if (sortedData.isEmpty()) {
            System.out.println("Нет данных для гистограммы.");
            return;
        }

        int left = 8;
        int top = 1;
        int chartHeight = 15;
        int bottom = top + chartHeight;
        int width = left + sortedData.size() * 3 + 4;

        Canvas canvas = new Canvas(width, 20);

        double maxValue = sortedData.values().stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0);

        double scaleStep = Math.max(1, Math.ceil(maxValue / 5));
        double scaleMax = scaleStep * 5;

        // Вертикальная ось
        for (int y = top; y <= bottom; y++) {
            canvas.setPixel(left, y, "|");
        }

        // Горизонтальная ось
        for (int x = left; x < width - 1; x++) {
            canvas.setPixel(x, bottom, "-");
        }

        // Значения вертикальной оси
        for (int i = 0; i <= 5; i++) {
            int y = bottom - i * 3;

            String label = String.format(
                    Locale.ROOT, "%7.0f", i * scaleStep);

            canvas.printTextLine(0, y, label);
            canvas.setPixel(left, y, "+");
        }

        // Столбцы гистограммы
        int index = 0;

        for (Map.Entry<Integer, Double> entry : sortedData.entrySet()) {

            int x = left + 1 + index * 3;

            int barHeight = (int) Math.round(
                    entry.getValue() / scaleMax * chartHeight);

            if (entry.getValue() > 0 && barHeight == 0) {
                barHeight = 1;
            }

            for (int y = bottom - barHeight; y < bottom; y++) {
                canvas.setPixel(x, y, "█");
                canvas.setPixel(x + 1, y, "█");
            }

            canvas.printTextLine(x, bottom + 1,
                    String.format(Locale.ROOT, "%02d", entry.getKey()));

            index++;
        }

        System.out.println(title);
        System.out.println(canvas);
        System.out.println("Дни симуляции");
    }
}