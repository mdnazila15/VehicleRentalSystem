package com.vehiclerental.dao;

import com.vehiclerental.model.Vehicle;
import com.vehiclerental.util.DatabaseConnection;
import com.vehiclerental.exception.DatabaseException;
import com.vehiclerental.exception.VehicleNotFoundException;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;


public class VehicleDAO {
    private static final Logger logger = Logger.getLogger(VehicleDAO.class.getName());


    public int createVehicle(Vehicle vehicle) throws DatabaseException {
        String sql = "INSERT INTO vehicles (make, model, year, type, color, license_plate, mileage, daily_rental_price, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, vehicle.getMake());
            pstmt.setString(2, vehicle.getModel());
            pstmt.setInt(3, vehicle.getYear());
            pstmt.setString(4, vehicle.getType().name());
            pstmt.setString(5, vehicle.getColor());
            pstmt.setString(6, vehicle.getLicensePlate());
            pstmt.setInt(7, vehicle.getMileage());
            pstmt.setBigDecimal(8, vehicle.getDailyRentalPrice());
            pstmt.setString(9, vehicle.getStatus().name());

            int rowsAffected = pstmt.executeUpdate();
            logger.info("Vehicle created successfully. Rows affected: " + rowsAffected);

            if (rowsAffected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int vehicleId = rs.getInt(1);
                        logger.info("Vehicle created with ID: " + vehicleId);
                        return vehicleId;
                    }
                }
            }
            throw new DatabaseException("Failed to create vehicle - no ID generated");

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error creating vehicle: " + e.getMessage(), e);
            throw new DatabaseException("Error creating vehicle: " + e.getMessage(), e);
        }
    }


    public Vehicle getVehicleById(int vehicleId) throws VehicleNotFoundException, DatabaseException {
        String sql = "SELECT * FROM vehicles WHERE vehicle_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, vehicleId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Vehicle vehicle = mapResultSetToVehicle(rs);
                    logger.info("Vehicle found with ID: " + vehicleId);
                    return vehicle;
                } else {
                    throw new VehicleNotFoundException("Vehicle not found with ID: " + vehicleId);
                }
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving vehicle: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving vehicle: " + e.getMessage(), e);
        }
    }


    public List<Vehicle> getAllVehicles() throws DatabaseException {
        String sql = "SELECT * FROM vehicles ORDER BY vehicle_id";
        List<Vehicle> vehicles = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }
            logger.info("Retrieved " + vehicles.size() + " vehicles");
            return vehicles;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving all vehicles: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving vehicles: " + e.getMessage(), e);
        }
    }


    public List<Vehicle> getAvailableVehicles() throws DatabaseException {
        String sql = "SELECT * FROM vehicles WHERE status = 'AVAILABLE' ORDER BY vehicle_id";
        List<Vehicle> vehicles = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }
            logger.info("Retrieved " + vehicles.size() + " available vehicles");
            return vehicles;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving available vehicles: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving available vehicles: " + e.getMessage(), e);
        }
    }


    public List<Vehicle> getVehiclesByType(Vehicle.VehicleType type) throws DatabaseException {
        String sql = "SELECT * FROM vehicles WHERE type = ? ORDER BY vehicle_id";
        List<Vehicle> vehicles = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, type.name());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    vehicles.add(mapResultSetToVehicle(rs));
                }
            }
            logger.info("Retrieved " + vehicles.size() + " vehicles of type: " + type);
            return vehicles;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving vehicles by type: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving vehicles by type: " + e.getMessage(), e);
        }
    }

    public boolean updateVehicle(Vehicle vehicle) throws DatabaseException {
        String sql = "UPDATE vehicles SET make = ?, model = ?, year = ?, type = ?, color = ?, " +
                "license_plate = ?, mileage = ?, daily_rental_price = ?, status = ? WHERE vehicle_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, vehicle.getMake());
            pstmt.setString(2, vehicle.getModel());
            pstmt.setInt(3, vehicle.getYear());
            pstmt.setString(4, vehicle.getType().name());
            pstmt.setString(5, vehicle.getColor());
            pstmt.setString(6, vehicle.getLicensePlate());
            pstmt.setInt(7, vehicle.getMileage());
            pstmt.setBigDecimal(8, vehicle.getDailyRentalPrice());
            pstmt.setString(9, vehicle.getStatus().name());
            pstmt.setInt(10, vehicle.getVehicleId());

            int rowsAffected = pstmt.executeUpdate();
            logger.info("Vehicle updated. Rows affected: " + rowsAffected);
            return rowsAffected > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error updating vehicle: " + e.getMessage(), e);
            throw new DatabaseException("Error updating vehicle: " + e.getMessage(), e);
        }
    }


    public boolean deleteVehicle(int vehicleId) throws DatabaseException {
        String sql = "UPDATE vehicles SET status = 'MAINTENANCE' WHERE vehicle_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, vehicleId);

            int rowsAffected = pstmt.executeUpdate();
            logger.info("Vehicle deleted (set to maintenance). Rows affected: " + rowsAffected);
            return rowsAffected > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error deleting vehicle: " + e.getMessage(), e);
            throw new DatabaseException("Error deleting vehicle: " + e.getMessage(), e);
        }
    }


    public boolean isVehicleAvailable(int vehicleId, Date startDate, Date endDate) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM rentals WHERE vehicle_id = ? AND status = 'ACTIVE' " +
                "AND ((start_date <= ? AND end_date >= ?) OR (start_date <= ? AND end_date >= ?))";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, vehicleId);
            pstmt.setDate(2, startDate);
            pstmt.setDate(3, startDate);
            pstmt.setDate(4, endDate);
            pstmt.setDate(5, endDate);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    return count == 0;
                }
            }
            return true;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error checking vehicle availability: " + e.getMessage(), e);
            throw new DatabaseException("Error checking vehicle availability: " + e.getMessage(), e);
        }
    }


    private Vehicle mapResultSetToVehicle(ResultSet rs) throws SQLException {
        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleId(rs.getInt("vehicle_id"));
        vehicle.setMake(rs.getString("make"));
        vehicle.setModel(rs.getString("model"));
        vehicle.setYear(rs.getInt("year"));

        String typeStr = rs.getString("type");
        if (typeStr != null) {
            vehicle.setType(Vehicle.VehicleType.valueOf(typeStr));
        }

        vehicle.setColor(rs.getString("color"));
        vehicle.setLicensePlate(rs.getString("license_plate"));
        vehicle.setMileage(rs.getInt("mileage"));

        BigDecimal price = rs.getBigDecimal("daily_rental_price");
        if (price != null) {
            vehicle.setDailyRentalPrice(price);
        }

        String statusStr = rs.getString("status");
        if (statusStr != null) {
            vehicle.setStatus(Vehicle.VehicleStatus.valueOf(statusStr));
        }

        return vehicle;
    }
}

