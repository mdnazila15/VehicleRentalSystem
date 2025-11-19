package com.vehiclerental.service;

import com.vehiclerental.dao.CustomerDAO;
import com.vehiclerental.exception.CustomerNotFoundException;
import com.vehiclerental.exception.DatabaseException;
import com.vehiclerental.exception.InvalidInputException;
import com.vehiclerental.model.Customer;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.regex.Pattern;
import java.util.logging.Logger;
import java.util.logging.Level;


public class CustomerService {
    private static final Logger logger = Logger.getLogger(CustomerService.class.getName());
    private CustomerDAO customerDAO;

    public CustomerService() {
        this.customerDAO = new CustomerDAO();
    }

    public Customer registerCustomer(String name, String email, String phone, String address,
                                     String licenseNumber, LocalDate dateOfBirth)
            throws InvalidInputException, DatabaseException {
        logger.info("Attempting to register new customer: " + email);

        validateCustomerInput(name, email, phone, licenseNumber, dateOfBirth);


        try {
            if (customerDAO.emailExists(email)) {
                throw new InvalidInputException("Email already exists: " + email);
            }
        } catch (DatabaseException e) {
            logger.log(Level.SEVERE, "Database error while checking email: " + e.getMessage(), e);
            throw e;
        }


        Period age = Period.between(dateOfBirth, LocalDate.now());
        if (age.getYears() < 18) {
            throw new InvalidInputException("Customer must be at least 18 years old");
        }

        Customer customer = new Customer(name, email, phone, address, licenseNumber, dateOfBirth);
        int customerId = customerDAO.createCustomer(customer);
        customer.setCustomerId(customerId);

        logger.info("Customer registered successfully with ID: " + customerId);
        return customer;
    }


    public Customer getCustomerById(int customerId) throws CustomerNotFoundException, DatabaseException {
        logger.info("Retrieving customer with ID: " + customerId);
        return customerDAO.getCustomerById(customerId);
    }


    public Customer getCustomerByEmail(String email) throws CustomerNotFoundException, DatabaseException {
        logger.info("Retrieving customer with email: " + email);
        return customerDAO.getCustomerByEmail(email);
    }


    public List<Customer> getAllCustomers() throws DatabaseException {
        logger.info("Retrieving all customers");
        return customerDAO.getAllCustomers();
    }


    public boolean updateCustomer(Customer customer) throws InvalidInputException, DatabaseException {
        logger.info("Updating customer with ID: " + customer.getCustomerId());

        validateCustomerInput(customer.getName(), customer.getEmail(), customer.getPhone(),
                customer.getLicenseNumber(), customer.getDateOfBirth());

        return customerDAO.updateCustomer(customer);
    }


    public boolean deleteCustomer(int customerId) throws DatabaseException {
        logger.info("Deleting customer with ID: " + customerId);
        return customerDAO.deleteCustomer(customerId);
    }


    private void validateCustomerInput(String name, String email, String phone,
                                       String licenseNumber, LocalDate dateOfBirth)
            throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Customer name cannot be empty");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new InvalidInputException("Email cannot be empty");
        }


        String emailPattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!Pattern.matches(emailPattern, email)) {
            throw new InvalidInputException("Invalid email format: " + email);
        }

        if (phone == null || phone.trim().isEmpty()) {
            throw new InvalidInputException("Phone number cannot be empty");
        }

        if (phone.length() < 10) {
            throw new InvalidInputException("Phone number must be at least 10 digits");
        }

        if (licenseNumber == null || licenseNumber.trim().isEmpty()) {
            throw new InvalidInputException("License number cannot be empty");
        }

        if (dateOfBirth == null) {
            throw new InvalidInputException("Date of birth cannot be null");
        }

        if (dateOfBirth.isAfter(LocalDate.now())) {
            throw new InvalidInputException("Date of birth cannot be in the future");
        }
    }
}


