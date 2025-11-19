package com.vehiclerental.service;

import com.vehiclerental.model.Rental;
import com.vehiclerental.model.Customer;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.exception.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RentalService
 */
@DisplayName("Rental Service Tests")
public class RentalServiceTest {
    private RentalService rentalService;
    private CustomerService customerService;
    private VehicleService vehicleService;
    private Customer testCustomer;
    private Vehicle testVehicle;

    @BeforeEach
    void setUp() throws Exception {
        rentalService = new RentalService();
        customerService = new CustomerService();
        vehicleService = new VehicleService();

        // Create test customer
        testCustomer = customerService.registerCustomer(
                "Test Customer",
                "test.rental@email.com",
                "1234567890",
                "123 Test St",
                "DL777777",
                LocalDate.of(1990, 1, 1)
        );

        // Create test vehicle
        testVehicle = vehicleService.addVehicle(
                "Test Make",
                "Test Model",
                2023,
                Vehicle.VehicleType.SEDAN,
                "Red",
                "TEST-RENT",
                0,
                new BigDecimal("50.00")
        );
    }

    @Test
    @DisplayName("Test create rental with valid data")
    void testCreateRentalValid() throws Exception {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = startDate.plusDays(7);

        Rental rental = rentalService.createRental(
                testCustomer.getCustomerId(),
                testVehicle.getVehicleId(),
                startDate,
                endDate,
                "Location A",
                "Location B"
        );

        assertNotNull(rental);
        assertTrue(rental.getRentalId() > 0);
        assertEquals(testCustomer.getCustomerId(), rental.getCustomerId());
        assertEquals(testVehicle.getVehicleId(), rental.getVehicleId());
        assertEquals(Rental.RentalStatus.ACTIVE, rental.getStatus());
        assertTrue(rental.getTotalCost().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("Test create rental with invalid dates")
    void testCreateRentalInvalidDates() {
        assertThrows(InvalidInputException.class, () -> {
            rentalService.createRental(
                    testCustomer.getCustomerId(),
                    testVehicle.getVehicleId(),
                    LocalDate.now().minusDays(1), // Past date
                    LocalDate.now().plusDays(7),
                    "Location A",
                    "Location B"
            );
        });
    }

    @Test
    @DisplayName("Test create rental with end date before start date")
    void testCreateRentalEndBeforeStart() {
        assertThrows(InvalidInputException.class, () -> {
            rentalService.createRental(
                    testCustomer.getCustomerId(),
                    testVehicle.getVehicleId(),
                    LocalDate.now().plusDays(7),
                    LocalDate.now().plusDays(1), // End before start
                    "Location A",
                    "Location B"
            );
        });
    }

    @Test
    @DisplayName("Test calculate rental cost")
    void testCalculateRentalCost() throws Exception {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = startDate.plusDays(5);

        BigDecimal cost = rentalService.calculateRentalCost(
                testVehicle.getVehicleId(),
                startDate,
                endDate
        );

        assertNotNull(cost);
        assertTrue(cost.compareTo(BigDecimal.ZERO) > 0);
        // 5 days + 1 (inclusive) = 6 days * 50 = 300
        assertEquals(new BigDecimal("300.00"), cost);
    }

    @Test
    @DisplayName("Test get rental by ID")
    void testGetRentalById() throws Exception {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = startDate.plusDays(3);

        Rental created = rentalService.createRental(
                testCustomer.getCustomerId(),
                testVehicle.getVehicleId(),
                startDate,
                endDate,
                "Location A",
                "Location B"
        );

        Rental retrieved = rentalService.getRentalById(created.getRentalId());

        assertNotNull(retrieved);
        assertEquals(created.getRentalId(), retrieved.getRentalId());
    }
}


