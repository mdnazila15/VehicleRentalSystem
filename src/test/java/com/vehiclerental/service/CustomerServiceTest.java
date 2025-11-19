package com.vehiclerental.service;

import com.vehiclerental.model.Customer;
import com.vehiclerental.exception.CustomerNotFoundException;
import com.vehiclerental.exception.DatabaseException;
import com.vehiclerental.exception.InvalidInputException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CustomerService
 */
@DisplayName("Customer Service Tests")
public class CustomerServiceTest {
    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }

    @Test
    @DisplayName("Test register customer with valid data")
    void testRegisterCustomerValid() throws Exception {
        Customer customer = customerService.registerCustomer(
                "Test User",
                "test.user@email.com",
                "1234567890",
                "123 Test St",
                "DL999999",
                LocalDate.of(1990, 1, 1)
        );

        assertNotNull(customer);
        assertTrue(customer.getCustomerId() > 0);
        assertEquals("Test User", customer.getName());
        assertEquals("test.user@email.com", customer.getEmail());
        assertEquals(Customer.CustomerStatus.ACTIVE, customer.getStatus());
    }

    @Test
    @DisplayName("Test register customer with invalid email")
    void testRegisterCustomerInvalidEmail() {
        assertThrows(InvalidInputException.class, () -> {
            customerService.registerCustomer(
                    "Test User",
                    "invalid-email",
                    "1234567890",
                    "123 Test St",
                    "DL999999",
                    LocalDate.of(1990, 1, 1)
            );
        });
    }

    @Test
    @DisplayName("Test register customer under 18 years old")
    void testRegisterCustomerUnderAge() {
        assertThrows(InvalidInputException.class, () -> {
            customerService.registerCustomer(
                    "Test User",
                    "test@email.com",
                    "1234567890",
                    "123 Test St",
                    "DL999999",
                    LocalDate.now().minusYears(17)
            );
        });
    }

    @Test
    @DisplayName("Test register customer with empty name")
    void testRegisterCustomerEmptyName() {
        assertThrows(InvalidInputException.class, () -> {
            customerService.registerCustomer(
                    "",
                    "test@email.com",
                    "1234567890",
                    "123 Test St",
                    "DL999999",
                    LocalDate.of(1990, 1, 1)
            );
        });
    }

    @Test
    @DisplayName("Test get customer by ID")
    void testGetCustomerById() throws Exception {
        // First create a customer
        Customer created = customerService.registerCustomer(
                "Test Customer",
                "test.customer@email.com",
                "1234567890",
                "123 Test St",
                "DL888888",
                LocalDate.of(1990, 1, 1)
        );

        // Then retrieve it
        Customer retrieved = customerService.getCustomerById(created.getCustomerId());

        assertNotNull(retrieved);
        assertEquals(created.getCustomerId(), retrieved.getCustomerId());
        assertEquals(created.getEmail(), retrieved.getEmail());
    }

    @Test
    @DisplayName("Test get customer by non-existent ID")
    void testGetCustomerByIdNotFound() {
        assertThrows(CustomerNotFoundException.class, () -> {
            customerService.getCustomerById(99999);
        });
    }
}

