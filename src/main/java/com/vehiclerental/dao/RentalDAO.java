package com.vehiclerental.dao;

import com.vehiclerental.model.Rental;
import com.vehiclerental.util.DatabaseConnection;
import com.vehiclerental.exception.DatabaseException;
import com.vehiclerental.exception.RentalNotFoundException;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;


public class RentalDAO {
    private static final Logger logger = Logger.getLogger(RentalDAO.class.getName());

    public int createRental(Rental rental) throws DatabaseException {
        String sql = "INSERT INTO rentals (customer_id, vehicle_id, start_date, end_date, " +
                "pickup_location, dropoff_location, total_cost, late_fee, status, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, rental.getCustomerId());
            pstmt.setInt(2, rental.getVehicleId());
            pstmt.setDate(3, Date.valueOf(rental.getStartDate()));
            pstmt.setDate(4, Date.valueOf(rental.getEndDate()));
            pstmt.setString(5, rental.getPickupLocation());
            pstmt.setString(6, rental.getDropoffLocation());
            pstmt.setBigDecimal(7, rental.getTotalCost());
            pstmt.setBigDecimal(8, rental.getLateFee());
            pstmt.setString(9, rental.getStatus().name());
            pstmt.setTimestamp(10, Timestamp.valueOf(rental.getCreatedAt()));

            int rowsAffected = pstmt.executeUpdate();
            logger.info("Rental created successfully. Rows affected: " + rowsAffected);

            if (rowsAffected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int rentalId = rs.getInt(1);
                        logger.info("Rental created with ID: " + rentalId);
                        return rentalId;
                    }
                }
            }
            throw new DatabaseException("Failed to create rental - no ID generated");

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error creating rental: " + e.getMessage(), e);
            throw new DatabaseException("Error creating rental: " + e.getMessage(), e);
        }
    }

    public Rental getRentalById(int rentalId) throws RentalNotFoundException, DatabaseException {
        String sql = "SELECT * FROM rentals WHERE rental_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, rentalId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Rental rental = mapResultSetToRental(rs);
                    logger.info("Rental found with ID: " + rentalId);
                    return rental;
                } else {
                    throw new RentalNotFoundException("Rental not found with ID: " + rentalId);
                }
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving rental: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving rental: " + e.getMessage(), e);
        }
    }


    public List<Rental> getAllRentals() throws DatabaseException {
        String sql = "SELECT * FROM rentals ORDER BY rental_id DESC";
        List<Rental> rentals = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                rentals.add(mapResultSetToRental(rs));
            }
            logger.info("Retrieved " + rentals.size() + " rentals");
            return rentals;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving all rentals: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving rentals: " + e.getMessage(), e);
        }
    }


    public List<Rental> getRentalsByCustomerId(int customerId) throws DatabaseException {
        String sql = "SELECT * FROM rentals WHERE customer_id = ? ORDER BY rental_id DESC";
        List<Rental> rentals = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rentals.add(mapResultSetToRental(rs));
                }
            }
            logger.info("Retrieved " + rentals.size() + " rentals for customer: " + customerId);
            return rentals;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving rentals by customer: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving rentals by customer: " + e.getMessage(), e);
        }
    }


    public List<Rental> getRentalsByVehicleId(int vehicleId) throws DatabaseException {
        String sql = "SELECT * FROM rentals WHERE vehicle_id = ? ORDER BY rental_id DESC";
        List<Rental> rentals = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, vehicleId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rentals.add(mapResultSetToRental(rs));
                }
            }
            logger.info("Retrieved " + rentals.size() + " rentals for vehicle: " + vehicleId);
            return rentals;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving rentals by vehicle: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving rentals by vehicle: " + e.getMessage(), e);
        }
    }


    public List<Rental> getActiveRentals() throws DatabaseException {
        String sql = "SELECT * FROM rentals WHERE status = 'ACTIVE' ORDER BY rental_id DESC";
        List<Rental> rentals = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                rentals.add(mapResultSetToRental(rs));
            }
            logger.info("Retrieved " + rentals.size() + " active rentals");
            return rentals;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving active rentals: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving active rentals: " + e.getMessage(), e);
        }
    }


    public boolean updateRental(Rental rental) throws DatabaseException {
        String sql = "UPDATE rentals SET customer_id = ?, vehicle_id = ?, start_date = ?, end_date = ?, " +
                "pickup_location = ?, dropoff_location = ?, return_date = ?, return_mileage = ?, " +
                "fuel_level = ?, damage_report = ?, total_cost = ?, late_fee = ?, status = ? " +
                "WHERE rental_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, rental.getCustomerId());
            pstmt.setInt(2, rental.getVehicleId());
            pstmt.setDate(3, Date.valueOf(rental.getStartDate()));
            pstmt.setDate(4, Date.valueOf(rental.getEndDate()));
            pstmt.setString(5, rental.getPickupLocation());
            pstmt.setString(6, rental.getDropoffLocation());

            if (rental.getReturnDate() != null) {
                pstmt.setDate(7, Date.valueOf(rental.getReturnDate()));
            } else {
                pstmt.setDate(7, null);
            }

            if (rental.getReturnMileage() != null) {
                pstmt.setInt(8, rental.getReturnMileage());
            } else {
                pstmt.setNull(8, Types.INTEGER);
            }

            pstmt.setString(9, rental.getFuelLevel());
            pstmt.setString(10, rental.getDamageReport());
            pstmt.setBigDecimal(11, rental.getTotalCost());
            pstmt.setBigDecimal(12, rental.getLateFee());
            pstmt.setString(13, rental.getStatus().name());
            pstmt.setInt(14, rental.getRentalId());

            int rowsAffected = pstmt.executeUpdate();
            logger.info("Rental updated. Rows affected: " + rowsAffected);
            return rowsAffected > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error updating rental: " + e.getMessage(), e);
            throw new DatabaseException("Error updating rental: " + e.getMessage(), e);
        }
    }


    private Rental mapResultSetToRental(ResultSet rs) throws SQLException {
        Rental rental = new Rental();
        rental.setRentalId(rs.getInt("rental_id"));
        rental.setCustomerId(rs.getInt("customer_id"));
        rental.setVehicleId(rs.getInt("vehicle_id"));

        Date startDate = rs.getDate("start_date");
        if (startDate != null) {
            rental.setStartDate(startDate.toLocalDate());
        }

        Date endDate = rs.getDate("end_date");
        if (endDate != null) {
            rental.setEndDate(endDate.toLocalDate());
        }

        rental.setPickupLocation(rs.getString("pickup_location"));
        rental.setDropoffLocation(rs.getString("dropoff_location"));

        Date returnDate = rs.getDate("return_date");
        if (returnDate != null) {
            rental.setReturnDate(returnDate.toLocalDate());
        }

        int returnMileage = rs.getInt("return_mileage");
        if (!rs.wasNull()) {
            rental.setReturnMileage(returnMileage);
        }

        rental.setFuelLevel(rs.getString("fuel_level"));
        rental.setDamageReport(rs.getString("damage_report"));

        BigDecimal totalCost = rs.getBigDecimal("total_cost");
        if (totalCost != null) {
            rental.setTotalCost(totalCost);
        }

        BigDecimal lateFee = rs.getBigDecimal("late_fee");
        if (lateFee != null) {
            rental.setLateFee(lateFee);
        }

        String statusStr = rs.getString("status");
        if (statusStr != null) {
            rental.setStatus(Rental.RentalStatus.valueOf(statusStr));
        }

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            rental.setCreatedAt(createdAt.toLocalDateTime());
        }

        return rental;
    }
}


