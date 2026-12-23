package model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ParkingLot {
    private final int capacity;
    private final Map<String, Car> parkedCars = new LinkedHashMap<>();

    public ParkingLot(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Вместимость парковки должна быть больше нуля");
        }
        this.capacity = capacity;
    }

    public boolean park(Car car) {
        if (isFull() || car.getState() != CarState.IN_TRANSIT
                || parkedCars.containsKey(car.getRegistrationNumber())) {
            return false;
        }
        parkedCars.put(car.getRegistrationNumber(), car);
        car.setState(CarState.PARKED);
        return true;
    }

    public boolean leave(Car car) {
        if (!parkedCars.remove(car.getRegistrationNumber(), car)) {
            return false;
        }
        car.setState(CarState.IN_TRANSIT);
        return true;
    }

    public boolean isFull() {
        return parkedCars.size() >= capacity;
    }

    public int getOccupiedCount() {
        return parkedCars.size();
    }

    public int getFreeSpaces() {
        return capacity - parkedCars.size();
    }

    public int getCapacity() {
        return capacity;
    }

    public List<Car> getParkedCars() {
        return List.copyOf(parkedCars.values());
    }
}
