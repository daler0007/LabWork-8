public class Main {

    public static void main(String[] args) {
        System.out.println("Запускаю симуляцию...");

        Simulation simulation = new Simulation();
        simulation.run();

        ReportService reports = new ReportService(simulation);

        System.out.println("Симуляция закончена!");
        System.out.println();

        Menu menu = new Menu(reports);
        menu.start();
    }
}
