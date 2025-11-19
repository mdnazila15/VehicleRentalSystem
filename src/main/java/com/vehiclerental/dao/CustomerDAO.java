package com.vehiclerental.dao;

import com.vehiclerental.model.Customer;
import com.vehiclerental.util.DatabaseConnection;
import com.vehiclerental.exception.DatabaseException;
import com.vehiclerental.exception.CustomerNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;


public class CustomerDAO {
    private static final Logger logger = Logger.getLogger(CustomerDAO.class.getName());


    public int createCustomer(Customer customer) throws DatabaseException {
        String sql = "INSERT INTO customers (name, email, phone, address, license_number, date_of_birth, status, registration_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getEmail());
            pstmt.setString(3, customer.getPhone());
            pstmt.setString(4, customer.getAddress());
            pstmt.setString(5, customer.getLicenseNumber());
            pstmt.setDate(6, Date.valueOf(customer.getDateOfBirth()));
            pstmt.setString(7, customer.getStatus().name());
            pstmt.setTimestamp(8, Timestamp.valueOf(customer.getRegistrationDate()));

            int rowsAffected = pstmt.executeUpdate();
            logger.info("Customer created successfully. Rows affected: " + rowsAffected);

            if (rowsAffected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int customerId = rs.getInt(1);
                        logger.info("Customer created with ID: " + customerId);
                        return customerId;
                    }
                }
            }
            throw new DatabaseException("Failed to create customer - no ID generated");

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error creating customer: " + e.getMessage(), e);
            throw new DatabaseException("Error creating customer: " + e.getMessage(), e);
        }
    }


    public Customer getCustomerById(int customerId) throws CustomerNotFoundException, DatabaseException {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Customer customer = mapResultSetToCustomer(rs);
                    logger.info("Customer found with ID: " + customerId);
                    return customer;
                } else {
                    throw new CustomerNotFoundException("Customer not found with ID: " + customerId);
                }
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving customer: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving customer: " + e.getMessage(), e);
        }
    }


    public Customer getCustomerByEmail(String email) throws CustomerNotFoundException, DatabaseException {
        String sql = "SELECT * FROM customers WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Customer customer = mapResultSetToCustomer(rs);
                    logger.info("Customer found with email: " + email);
                    return customer;
                } else {
                    throw new CustomerNotFoundException("Customer not found with email: " + email);
                }
            }
        }
        catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving customer by email: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving customer: " + e.getMessage(), e);
        }
    }


    public List<Customer> getAllCustomers() throws DatabaseException {
        String sql = "SELECT * FROM customers ORDER BY customer_id";
        List<Customer> customers = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                customers.add(mapResultSetToCustomer(rs));
            }
            logger.info("Retrieved " + customers.size() + " customers");
            return customers;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving all customers: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving customers: " + e.getMessage(), e);
        }
    }


    public boolean updateCustomer(Customer customer) throws DatabaseException {
        String sql = "UPDATE customers SET name = ?, email = ?, phone = ?, address = ?, " +
                "license_number = ?, date_of_birth = ?, status = ? WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getEmail());
            pstmt.setString(3, customer.getPhone());
            pstmt.setString(4, customer.getAddress());
            pstmt.setString(5, customer.getLicenseNumber());
            pstmt.setDate(6, Date.valueOf(customer.getDateOfBirth()));
            pstmt.setString(7, customer.getStatus().name());
            pstmt.setInt(8, customer.getCustomerId());

            int rowsAffected = pstmt.executeUpdate();
            logger.info("Customer updated. Rows affected: " + rowsAffected);
            return rowsAffected > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error updating customer: " + e.getMessage(), e);
            throw new DatabaseException("Error updating customer: " + e.getMessage(), e);
        }
    }

    public boolean deleteCustomer(int customerId) throws DatabaseException {
        String sql = "UPDATE customers SET status = 'INACTIVE' WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            int rowsAffected = pstmt.executeUpdate();
            logger.info("Customer deleted (inactivated). Rows affected: " + rowsAffected);
            return rowsAffected > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error deleting customer: " + e.getMessage(), e);
            throw new DatabaseException("Error deleting customer: " + e.getMessage(), e);
        }
    }


    public boolean emailExists(String email) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM customers WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            return false;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error checking email existence: " + e.getMessage(), e);
            throw new DatabaseException("Error checking email: " + e.getMessage(), e);
        }
    }


    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setCustomerId(rs.getInt("customer_id"));
        customer.setName(rs.getString("name"));
        customer.setEmail(rs.getString("email"));
        customer.setPhone(rs.getString("phone"));
        customer.setAddress(rs.getString("address"));
        customer.setLicenseNumber(rs.getString("license_number"));

        Date dob = rs.getDate("date_of_birth");
        if (dob != null) {
            customer.setDateOfBirth(dob.toLocalDate());
        }

        Timestamp regDate = rs.getTimestamp("registration_date");
        if (regDate != null) {
            customer.setRegistrationDate(regDate.toLocalDateTime());
        }

        String statusStr = rs.getString("status");
        if (statusStr != null) {
            customer.setStatus(Customer.CustomerStatus.valueOf(statusStr));
        }

        return customer;
    }
}


