package com.vehiclerental.dao;

import com.vehiclerental.model.Payment;
import com.vehiclerental.util.DatabaseConnection;
import com.vehiclerental.exception.DatabaseException;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;


public class PaymentDAO {
    private static final Logger logger = Logger.getLogger(PaymentDAO.class.getName());


    public int createPayment(Payment payment) throws DatabaseException {
        String sql = "INSERT INTO payments (rental_id, amount, payment_method, payment_date, transaction_id) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, payment.getRentalId());
            pstmt.setBigDecimal(2, payment.getAmount());
            pstmt.setString(3, payment.getPaymentMethod().name());
            pstmt.setTimestamp(4, Timestamp.valueOf(payment.getPaymentDate()));
            pstmt.setString(5, payment.getTransactionId());

            int rowsAffected = pstmt.executeUpdate();
            logger.info("Payment created successfully. Rows affected: " + rowsAffected);

            if (rowsAffected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int paymentId = rs.getInt(1);
                        logger.info("Payment created with ID: " + paymentId);
                        return paymentId;
                    }
                }
            }
            throw new DatabaseException("Failed to create payment - no ID generated");

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error creating payment: " + e.getMessage(), e);
            throw new DatabaseException("Error creating payment: " + e.getMessage(), e);
        }
    }


    public Payment getPaymentById(int paymentId) throws DatabaseException {
        String sql = "SELECT * FROM payments WHERE payment_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, paymentId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Payment payment = mapResultSetToPayment(rs);
                    logger.info("Payment found with ID: " + paymentId);
                    return payment;
                }
            }
            return null;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving payment: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving payment: " + e.getMessage(), e);
        }
    }

    public List<Payment> getPaymentsByRentalId(int rentalId) throws DatabaseException {
        String sql = "SELECT * FROM payments WHERE rental_id = ? ORDER BY payment_date DESC";
        List<Payment> payments = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, rentalId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSetToPayment(rs));
                }
            }
            logger.info("Retrieved " + payments.size() + " payments for rental: " + rentalId);
            return payments;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving payments by rental: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving payments by rental: " + e.getMessage(), e);
        }
    }


    public List<Payment> getAllPayments() throws DatabaseException {
        String sql = "SELECT * FROM payments ORDER BY payment_date DESC";
        List<Payment> payments = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
            logger.info("Retrieved " + payments.size() + " payments");
            return payments;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving all payments: " + e.getMessage(), e);
            throw new DatabaseException("Error retrieving payments: " + e.getMessage(), e);
        }
    }


    public BigDecimal getTotalPaymentsByRentalId(int rentalId) throws DatabaseException {
        String sql = "SELECT SUM(amount) FROM payments WHERE rental_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, rentalId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal(1);
                    return total != null ? total : BigDecimal.ZERO;
                }
            }
            return BigDecimal.ZERO;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error calculating total payments: " + e.getMessage(), e);
            throw new DatabaseException("Error calculating total payments: " + e.getMessage(), e);
        }
    }


    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setRentalId(rs.getInt("rental_id"));

        BigDecimal amount = rs.getBigDecimal("amount");
        if (amount != null) {
            payment.setAmount(amount);
        }

        String methodStr = rs.getString("payment_method");
        if (methodStr != null) {
            payment.setPaymentMethod(Payment.PaymentMethod.valueOf(methodStr));
        }

        Timestamp paymentDate = rs.getTimestamp("payment_date");
        if (paymentDate != null) {
            payment.setPaymentDate(paymentDate.toLocalDateTime());
        }

        payment.setTransactionId(rs.getString("transaction_id"));

        return payment;
    }
}


