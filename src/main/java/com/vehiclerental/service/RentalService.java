package com.vehiclerental.service;

import com.vehiclerental.dao.RentalDAO;
import com.vehiclerental.dao.VehicleDAO;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.exception.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.logging.Logger;


public class RentalService {
    private static final Logger logger = Logger.getLogger(RentalService.class.getName());
    private RentalDAO rentalDAO;
    private VehicleDAO vehicleDAO;
    private VehicleService vehicleService;
    private CustomerService customerService;

    public RentalService() {
        this.rentalDAO = new RentalDAO();
        this.vehicleDAO = new VehicleDAO();
        this.vehicleService = new VehicleService();
        this.customerService = new CustomerService();
    }


    public Rental createRental(int customerId, int vehicleId, LocalDate startDate, LocalDate endDate,
                               String pickupLocation, String dropoffLocation)
            throws CustomerNotFoundException, VehicleNotFoundException, VehicleNotAvailableException,
            InvalidInputException, DatabaseException {
        logger.info("Creating rental for customer: " + customerId + ", vehicle: " + vehicleId);


        if (startDate == null || endDate == null) {
            throw new InvalidInputException("Start date and end date cannot be null");
        }

        if (startDate.isBefore(LocalDate.now())) {
            throw new InvalidInputException("Start date cannot be in the past");
        }

        if (endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
            throw new InvalidInputException("End date must be after start date");
        }


        customerService.getCustomerById(customerId);


        Vehicle vehicle = vehicleService.getVehicleById(vehicleId);
        vehicleService.isVehicleAvailable(vehicleId, startDate, endDate);


        BigDecimal totalCost = calculateRentalCost(vehicleId, startDate, endDate);


        Rental rental = new Rental(customerId, vehicleId, startDate, endDate, pickupLocation, dropoffLocation, totalCost);
        int rentalId = rentalDAO.createRental(rental);
        rental.setRentalId(rentalId);


        vehicle.setStatus(Vehicle.VehicleStatus.RENTED);
        vehicleDAO.updateVehicle(vehicle);

        logger.info("Rental created successfully with ID: " + rentalId);
        return rental;
    }


    public Rental getRentalById(int rentalId) throws RentalNotFoundException, DatabaseException {
        logger.info("Retrieving rental with ID: " + rentalId);
        return rentalDAO.getRentalById(rentalId);
    }


    public List<Rental> getAllRentals() throws DatabaseException {
        logger.info("Retrieving all rentals");
        return rentalDAO.getAllRentals();
    }

    public List<Rental> getRentalsByCustomerId(int customerId) throws DatabaseException {
        logger.info("Retrieving rentals for customer: " + customerId);
        return rentalDAO.getRentalsByCustomerId(customerId);
    }


    public List<Rental> getActiveRentals() throws DatabaseException {
        logger.info("Retrieving active rentals");
        return rentalDAO.getActiveRentals();
    }


    public boolean cancelRental(int rentalId) throws RentalNotFoundException, VehicleNotFoundException, InvalidInputException, DatabaseException {
        logger.info("Cancelling rental with ID: " + rentalId);

        Rental rental = rentalDAO.getRentalById(rentalId);

        if (rental.getStatus() != Rental.RentalStatus.ACTIVE) {
            throw new InvalidInputException("Only active rentals can be cancelled");
        }


        if (rental.getStartDate().isBefore(LocalDate.now())) {
            throw new InvalidInputException("Cannot cancel rental that has already started");
        }


        rental.setStatus(Rental.RentalStatus.CANCELLED);
        rentalDAO.updateRental(rental);


        Vehicle vehicle = vehicleDAO.getVehicleById(rental.getVehicleId());
        vehicle.setStatus(Vehicle.VehicleStatus.AVAILABLE);
        vehicleDAO.updateVehicle(vehicle);

        logger.info("Rental cancelled successfully: " + rentalId);
        return true;
    }

    public Rental extendRental(int rentalId, LocalDate newEndDate)
            throws RentalNotFoundException, VehicleNotFoundException, VehicleNotAvailableException, InvalidInputException, DatabaseException {
        logger.info("Extending rental with ID: " + rentalId);

        Rental rental = rentalDAO.getRentalById(rentalId);

        if (rental.getStatus() != Rental.RentalStatus.ACTIVE) {
            throw new InvalidInputException("Only active rentals can be extended");
        }

        if (newEndDate.isBefore(rental.getEndDate()) || newEndDate.isEqual(rental.getEndDate())) {
            throw new InvalidInputException("New end date must be after current end date");
        }


        LocalDate originalEndDate = rental.getEndDate();
        vehicleService.isVehicleAvailable(rental.getVehicleId(), originalEndDate.plusDays(1), newEndDate);


        BigDecimal additionalCost = calculateRentalCost(rental.getVehicleId(), rental.getEndDate().plusDays(1), newEndDate);
        BigDecimal newTotalCost = rental.getTotalCost().add(additionalCost);


        rental.setEndDate(newEndDate);
        rental.setTotalCost(newTotalCost);
        rentalDAO.updateRental(rental);

        logger.info("Rental extended successfully: " + rentalId);
        return rental;
    }


    public Rental returnVehicle(int rentalId, LocalDate returnDate, int returnMileage,
                                String fuelLevel, String damageReport)
            throws RentalNotFoundException, VehicleNotFoundException, InvalidInputException, DatabaseException {
        logger.info("Processing vehicle return for rental ID: " + rentalId);

        Rental rental = rentalDAO.getRentalById(rentalId);

        if (rental.getStatus() != Rental.RentalStatus.ACTIVE) {
            throw new InvalidInputException("Only active rentals can be returned");
        }

        if (returnDate == null) {
            returnDate = LocalDate.now();
        }


        Vehicle vehicle = vehicleDAO.getVehicleById(rental.getVehicleId());


        BigDecimal lateFee = BigDecimal.ZERO;
        if (returnDate.isAfter(rental.getEndDate())) {
            long daysLate = ChronoUnit.DAYS.between(rental.getEndDate(), returnDate);
            lateFee = vehicle.getDailyRentalPrice().multiply(BigDecimal.valueOf(daysLate)).multiply(BigDecimal.valueOf(1.5));
            rental.setLateFee(lateFee);
        }


        rental.setReturnDate(returnDate);
        rental.setReturnMileage(returnMileage);
        rental.setFuelLevel(fuelLevel);
        rental.setDamageReport(damageReport);
        rental.setStatus(Rental.RentalStatus.COMPLETED);
        rental.setTotalCost(rental.getTotalCost().add(lateFee));
        rentalDAO.updateRental(rental);


        if (damageReport != null && !damageReport.trim().isEmpty()) {
            vehicle.setStatus(Vehicle.VehicleStatus.MAINTENANCE);
        } else {
            vehicle.setStatus(Vehicle.VehicleStatus.AVAILABLE);
        }
        vehicle.setMileage(returnMileage);
        vehicleDAO.updateVehicle(vehicle);

        logger.info("Vehicle returned successfully for rental: " + rentalId);
        return rental;
    }


    public BigDecimal calculateRentalCost(int vehicleId, LocalDate startDate, LocalDate endDate)
            throws VehicleNotFoundException, DatabaseException {
        Vehicle vehicle = vehicleDAO.getVehicleById(vehicleId);

        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1; // Include both start and end days
        BigDecimal totalCost = vehicle.getDailyRentalPrice().multiply(BigDecimal.valueOf(days));

        logger.info("Calculated rental cost: " + totalCost + " for " + days + " days");
        return totalCost;
    }
}

