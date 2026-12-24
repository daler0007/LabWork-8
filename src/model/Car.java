package model;

public class Car {
    private final String registrationNumber;
    private CarState state;

    public Car(String registrationNumber) {
        this.registrationNumber = registrationNumber;
        this.state = CarState.IN_TRANSIT;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public CarState getState() {
        return state;
    }

    public void setState(CarState state) {
        this.state = state;
    }
}