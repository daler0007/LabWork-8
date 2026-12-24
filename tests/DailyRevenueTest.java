
import model.DailyRevenue;
import model.ParkingSession;
import service.DailyRevenueService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DailyRevenueTest {

    public static void main(String[] args) {

        List<ParkingSession> sessions = new ArrayList<>();

        ParkingSession session = new ParkingSession(
                "TEST-123",
                LocalDateTime.of(2026, 12, 22, 20, 0),
                LocalDateTime.of(2026, 12, 23, 10, 0)
        );

        sessions.add(session);

        DailyRevenueService service = new DailyRevenueService();

        List<DailyRevenue> result =
                service.calculateDailyRevenue(sessions);

        for (DailyRevenue revenue : result) {
            System.out.println(revenue);
        }
    }
}
