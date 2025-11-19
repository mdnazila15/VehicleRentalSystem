package com.vehiclerental.service;

import com.vehiclerental.dao.PaymentDAO;
import com.vehiclerental.model.Payment;
import com.vehiclerental.exception.DatabaseException;
import com.vehiclerental.exception.InvalidInputException;
import com.vehiclerental.exception.RentalNotFoundException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;


public class PaymentService {
    private static final Logger logger = Logger.getLogger(PaymentService.class.getName());
    private PaymentDAO paymentDAO;
    private RentalService rentalService;

    public PaymentService() {
        this.paymentDAO = new PaymentDAO();
        this.rentalService = new RentalService();
    }


    public Payment processPayment(int rentalId, BigDecimal amount, Payment.PaymentMethod paymentMethod)
            throws RentalNotFoundException, InvalidInputException, DatabaseException {
        logger.info("Processing payment for rental ID: " + rentalId);


        rentalService.getRentalById(rentalId);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidInputException("Payment amount must be greater than zero");
        }

        if (paymentMethod == null) {
            throw new InvalidInputException("Payment method cannot be null");
        }


        String transactionId = generateTransactionId();


        Payment payment = new Payment(rentalId, amount, paymentMethod);
        payment.setTransactionId(transactionId);

        int paymentId = paymentDAO.createPayment(payment);
        payment.setPaymentId(paymentId);

        logger.info("Payment processed successfully with ID: " + paymentId + ", Transaction ID: " + transactionId);
        return payment;
    }


    public Payment getPaymentById(int paymentId) throws DatabaseException {
        logger.info("Retrieving payment with ID: " + paymentId);
        return paymentDAO.getPaymentById(paymentId);
    }


    public List<Payment> getPaymentsByRentalId(int rentalId) throws DatabaseException {
        logger.info("Retrieving payments for rental: " + rentalId);
        return paymentDAO.getPaymentsByRentalId(rentalId);
    }


    public List<Payment> getAllPayments() throws DatabaseException {
        logger.info("Retrieving all payments");
        return paymentDAO.getAllPayments();
    }


    public BigDecimal getTotalPaymentsByRentalId(int rentalId) throws DatabaseException {
        logger.info("Calculating total payments for rental: " + rentalId);
        return paymentDAO.getTotalPaymentsByRentalId(rentalId);
    }


    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}

