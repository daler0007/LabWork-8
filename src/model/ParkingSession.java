
package model;

import java.time.LocalDateTime;

public class ParkingSession {

    private String registrationNumber;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;

    public ParkingSession(String registrationNumber,
                          LocalDateTime entryTime,
                          LocalDateTime exitTime) {

        this.registrationNumber = registrationNumber;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }
}
