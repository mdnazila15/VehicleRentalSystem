package com.vehiclerental.model;

import java.math.BigDecimal;


public class Vehicle {
    private int vehicleId;
    private String make;
    private String model;
    private int year;
    private VehicleType type;
    private String color;
    private String licensePlate;
    private int mileage;
    private BigDecimal dailyRentalPrice;
    private VehicleStatus status;

    public enum VehicleType {
        SEDAN, SUV, TRUCK, MOTORCYCLE, VAN, COUPE
    }

    public enum VehicleStatus {
        AVAILABLE, RENTED, MAINTENANCE
    }

    // Default constructor
    public Vehicle() {
    }

    // Constructor without ID (for new vehicles)
    public Vehicle(String make, String model, int year, VehicleType type,
                   String color, String licensePlate, int mileage, BigDecimal dailyRentalPrice) {
        this.make = make;
        this.model = model;
        this.year = year;
        this.type = type;
        this.color = color;
        this.licensePlate = licensePlate;
        this.mileage = mileage;
        this.dailyRentalPrice = dailyRentalPrice;
        this.status = VehicleStatus.AVAILABLE;
    }

    // Full constructor
    public Vehicle(int vehicleId, String make, String model, int year, VehicleType type,
                   String color, String licensePlate, int mileage, BigDecimal dailyRentalPrice,
                   VehicleStatus status) {
        this.vehicleId = vehicleId;
        this.make = make;
        this.model = model;
        this.year = year;
        this.type = type;
        this.color = color;
        this.licensePlate = licensePlate;
        this.mileage = mileage;
        this.dailyRentalPrice = dailyRentalPrice;
        this.status = status;
    }

    // Getters and Setters
    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getMake() {
        return make;
    }

    public void setMake(String make) {
        this.make = make;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public VehicleType getType() {
        return type;
    }

    public void setType(VehicleType type) {
        this.type = type;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public int getMileage() {
        return mileage;
    }

    public void setMileage(int mileage) {
        this.mileage = mileage;
    }

    public BigDecimal getDailyRentalPrice() {
        return dailyRentalPrice;
    }

    public void setDailyRentalPrice(BigDecimal dailyRentalPrice) {
        this.dailyRentalPrice = dailyRentalPrice;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "vehicleId=" + vehicleId +
                ", make='" + make + '\'' +
                ", model='" + model + '\'' +
                ", year=" + year +
                ", type=" + type +
                ", color='" + color + '\'' +
                ", licensePlate='" + licensePlate + '\'' +
                ", mileage=" + mileage +
                ", dailyRentalPrice=" + dailyRentalPrice +
                ", status=" + status +
                '}';
    }
}


