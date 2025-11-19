package com.vehiclerental.service;

import com.vehiclerental.dao.VehicleDAO;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.exception.VehicleNotFoundException;
import com.vehiclerental.exception.DatabaseException;
import com.vehiclerental.exception.InvalidInputException;
import com.vehiclerental.exception.VehicleNotAvailableException;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;


public class VehicleService {
    private static final Logger logger = Logger.getLogger(VehicleService.class.getName());
    private VehicleDAO vehicleDAO;

    public VehicleService() {
        this.vehicleDAO = new VehicleDAO();
    }


    public Vehicle addVehicle(String make, String model, int year, Vehicle.VehicleType type,
                              String color, String licensePlate, int mileage, BigDecimal dailyRentalPrice)
            throws InvalidInputException, DatabaseException {
        logger.info("Attempting to add new vehicle: " + licensePlate);


        validateVehicleInput(make, model, year, licensePlate, dailyRentalPrice);


        Vehicle vehicle = new Vehicle(make, model, year, type, color, licensePlate, mileage, dailyRentalPrice);
        int vehicleId = vehicleDAO.createVehicle(vehicle);
        vehicle.setVehicleId(vehicleId);

        logger.info("Vehicle added successfully with ID: " + vehicleId);
        return vehicle;
    }


    public Vehicle getVehicleById(int vehicleId) throws VehicleNotFoundException, DatabaseException {
        logger.info("Retrieving vehicle with ID: " + vehicleId);
        return vehicleDAO.getVehicleById(vehicleId);
    }


    public List<Vehicle> getAllVehicles() throws DatabaseException {
        logger.info("Retrieving all vehicles");
        return vehicleDAO.getAllVehicles();
    }


    public List<Vehicle> getAvailableVehicles() throws DatabaseException {
        logger.info("Retrieving available vehicles");
        return vehicleDAO.getAvailableVehicles();
    }


    public List<Vehicle> getVehiclesByType(Vehicle.VehicleType type) throws DatabaseException {
        logger.info("Retrieving vehicles by type: " + type);
        return vehicleDAO.getVehiclesByType(type);
    }


    public boolean updateVehicle(Vehicle vehicle) throws InvalidInputException, DatabaseException {
        logger.info("Updating vehicle with ID: " + vehicle.getVehicleId());

        validateVehicleInput(vehicle.getMake(), vehicle.getModel(), vehicle.getYear(),
                vehicle.getLicensePlate(), vehicle.getDailyRentalPrice());

        return vehicleDAO.updateVehicle(vehicle);
    }


    public boolean deleteVehicle(int vehicleId) throws DatabaseException {
        logger.info("Deleting vehicle with ID: " + vehicleId);
        return vehicleDAO.deleteVehicle(vehicleId);
    }


    public boolean isVehicleAvailable(int vehicleId, LocalDate startDate, LocalDate endDate)
            throws VehicleNotFoundException, DatabaseException, VehicleNotAvailableException {
        logger.info("Checking availability for vehicle ID: " + vehicleId);


        Vehicle vehicle = vehicleDAO.getVehicleById(vehicleId);


        if (vehicle.getStatus() != Vehicle.VehicleStatus.AVAILABLE) {
            throw new VehicleNotAvailableException("Vehicle is not available. Current status: " + vehicle.getStatus());
        }


        Date sqlStartDate = Date.valueOf(startDate);
        Date sqlEndDate = Date.valueOf(endDate);

        boolean available = vehicleDAO.isVehicleAvailable(vehicleId, sqlStartDate, sqlEndDate);

        if (!available) {
            throw new VehicleNotAvailableException("Vehicle is already rented for the selected date range");
        }

        return true;
    }


    private void validateVehicleInput(String make, String model, int year, String licensePlate, BigDecimal price)
            throws InvalidInputException {
        if (make == null || make.trim().isEmpty()) {
            throw new InvalidInputException("Vehicle make cannot be empty");
        }

        if (model == null || model.trim().isEmpty()) {
            throw new InvalidInputException("Vehicle model cannot be empty");
        }

        int currentYear = LocalDate.now().getYear();
        if (year < 1900 || year > currentYear + 1) {
            throw new InvalidInputException("Invalid vehicle year: " + year);
        }

        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            throw new InvalidInputException("License plate cannot be empty");
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidInputException("Daily rental price must be greater than zero");
        }
    }
}

