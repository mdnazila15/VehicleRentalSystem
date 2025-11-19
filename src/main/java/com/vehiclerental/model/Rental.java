package com.vehiclerental.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;


public class Rental {
    private int rentalId;
    private int customerId;
    private int vehicleId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String pickupLocation;
    private String dropoffLocation;
    private LocalDate returnDate;
    private Integer returnMileage;
    private String fuelLevel;
    private String damageReport;
    private BigDecimal totalCost;
    private BigDecimal lateFee;
    private RentalStatus status;
    private LocalDateTime createdAt;

    public enum RentalStatus {
        ACTIVE, COMPLETED, CANCELLED
    }

    // Default constructor
    public Rental() {
    }

    // Constructor for creating new rental
    public Rental(int customerId, int vehicleId, LocalDate startDate, LocalDate endDate,
                  String pickupLocation, String dropoffLocation, BigDecimal totalCost) {
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.totalCost = totalCost;
        this.status = RentalStatus.ACTIVE;
        this.lateFee = BigDecimal.ZERO;
        this.createdAt = LocalDateTime.now();
    }

    // Full constructor
    public Rental(int rentalId, int customerId, int vehicleId, LocalDate startDate, LocalDate endDate,
                  String pickupLocation, String dropoffLocation, LocalDate returnDate,
                  Integer returnMileage, String fuelLevel, String damageReport,
                  BigDecimal totalCost, BigDecimal lateFee, RentalStatus status, LocalDateTime createdAt) {
        this.rentalId = rentalId;
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.returnDate = returnDate;
        this.returnMileage = returnMileage;
        this.fuelLevel = fuelLevel;
        this.damageReport = damageReport;
        this.totalCost = totalCost;
        this.lateFee = lateFee;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getRentalId() {
        return rentalId;
    }

    public void setRentalId(int rentalId) {
        this.rentalId = rentalId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getDropoffLocation() {
        return dropoffLocation;
    }

    public void setDropoffLocation(String dropoffLocation) {
        this.dropoffLocation = dropoffLocation;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public Integer getReturnMileage() {
        return returnMileage;
    }

    public void setReturnMileage(Integer returnMileage) {
        this.returnMileage = returnMileage;
    }

    public String getFuelLevel() {
        return fuelLevel;
    }

    public void setFuelLevel(String fuelLevel) {
        this.fuelLevel = fuelLevel;
    }

    public String getDamageReport() {
        return damageReport;
    }

    public void setDamageReport(String damageReport) {
        this.damageReport = damageReport;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public BigDecimal getLateFee() {
        return lateFee;
    }

    public void setLateFee(BigDecimal lateFee) {
        this.lateFee = lateFee;
    }

    public RentalStatus getStatus() {
        return status;
    }

    public void setStatus(RentalStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Rental{" +
                "rentalId=" + rentalId +
                ", customerId=" + customerId +
                ", vehicleId=" + vehicleId +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", pickupLocation='" + pickupLocation + '\'' +
                ", dropoffLocation='" + dropoffLocation + '\'' +
                ", returnDate=" + returnDate +
                ", returnMileage=" + returnMileage +
                ", totalCost=" + totalCost +
                ", lateFee=" + lateFee +
                ", status=" + status +
                '}';
    }
}


