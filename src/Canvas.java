import java.awt.Color;
import java.awt.Graphics;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class Canvas extends JPanel {

    private String title;
    private Map<Integer, Double> data;

    public Canvas(String title, Map<Integer, Double> data) {
        this.title = title;
        this.data = data;
        setBackground(Color.WHITE);
    }

    public static void show(String title, Map<Integer, Double> data) {
        JFrame window = new JFrame(title);
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.add(new Canvas(title, data));
        window.setSize(1000, 600);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int left = 60;
        int right = 20;
        int top = 50;
        int bottom = 50;

        int chartWidth = getWidth() - left - right;
        int chartHeight = getHeight() - top - bottom;

        g.setColor(Color.BLACK);
        g.drawString(title, left, 30);

        if (data == null || data.isEmpty()) {
            g.drawString("Нет данных", left, top + 20);
            return;
        }

        double max = 0;
        for (double value : data.values()) {
            if (value > max) {
                max = value;
            }
        }
        if (max == 0) {
            max = 1;
        }

        g.drawLine(left, top, left, top + chartHeight);
        g.drawLine(left, top + chartHeight, left + chartWidth, top + chartHeight);

        for (int i = 0; i <= 5; i++) {
            double value = max * i / 5;
            int y = top + chartHeight - chartHeight * i / 5;
            g.drawString(String.format("%.1f", value), 5, y + 4);
            g.drawLine(left - 3, y, left, y);
        }

        int count = data.size();
        int slotWidth = chartWidth / count;
        int barWidth = slotWidth - 6;

        int index = 0;
        for (int day : data.keySet()) {
            double value = data.get(day);

            int barHeight = (int) (value / max * chartHeight);
            int x = left + index * slotWidth + 3;
            int y = top + chartHeight - barHeight;

            g.setColor(Color.BLUE);
            g.fillRect(x, y, barWidth, barHeight);

            g.setColor(Color.BLACK);
            g.drawString(String.valueOf(day), x, top + chartHeight + 15);

            index++;
        }

        g.drawString("День", left + chartWidth / 2, top + chartHeight + 40);
    }
}
