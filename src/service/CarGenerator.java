package service;

import model.Car;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CarGenerator {

    public List<Car> generateCars(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException(
                    "Количество автомобилей должно быть больше нуля!");
        }
        List<Car> cars = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            String registrationNumber = String.format(Locale.ROOT, "KG-%04d", i);
            cars.add(new Car(registrationNumber));
        }
        return cars;
    }
}
