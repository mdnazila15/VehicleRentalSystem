package com.vehiclerental.service;

import com.vehiclerental.model.Vehicle;
import com.vehiclerental.exception.VehicleNotFoundException;
import com.vehiclerental.exception.DatabaseException;
import com.vehiclerental.exception.InvalidInputException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for VehicleService
 */
@DisplayName("Vehicle Service Tests")
public class VehicleServiceTest {
    private VehicleService vehicleService;

    @BeforeEach
    void setUp() {
        vehicleService = new VehicleService();
    }

    @Test
    @DisplayName("Test add vehicle with valid data")
    void testAddVehicleValid() throws Exception {
        Vehicle vehicle = vehicleService.addVehicle(
                "Toyota",
                "Camry",
                2023,
                Vehicle.VehicleType.SEDAN,
                "Black",
                "TEST-1234",
                0,
                new BigDecimal("50.00")
        );

        assertNotNull(vehicle);
        assertTrue(vehicle.getVehicleId() > 0);
        assertEquals("Toyota", vehicle.getMake());
        assertEquals("Camry", vehicle.getModel());
        assertEquals(Vehicle.VehicleStatus.AVAILABLE, vehicle.getStatus());
    }

    @Test
    @DisplayName("Test add vehicle with invalid price")
    void testAddVehicleInvalidPrice() {
        assertThrows(InvalidInputException.class, () -> {
            vehicleService.addVehicle(
                    "Toyota",
                    "Camry",
                    2023,
                    Vehicle.VehicleType.SEDAN,
                    "Black",
                    "TEST-1234",
                    0,
                    BigDecimal.ZERO
            );
        });
    }

    @Test
    @DisplayName("Test add vehicle with empty make")
    void testAddVehicleEmptyMake() {
        assertThrows(InvalidInputException.class, () -> {
            vehicleService.addVehicle(
                    "",
                    "Camry",
                    2023,
                    Vehicle.VehicleType.SEDAN,
                    "Black",
                    "TEST-1234",
                    0,
                    new BigDecimal("50.00")
            );
        });
    }

    @Test
    @DisplayName("Test get vehicle by ID")
    void testGetVehicleById() throws Exception {
        // First create a vehicle
        Vehicle created = vehicleService.addVehicle(
                "Honda",
                "Civic",
                2022,
                Vehicle.VehicleType.SEDAN,
                "White",
                "TEST-5678",
                10000,
                new BigDecimal("45.00")
        );

        // Then retrieve it
        Vehicle retrieved = vehicleService.getVehicleById(created.getVehicleId());

        assertNotNull(retrieved);
        assertEquals(created.getVehicleId(), retrieved.getVehicleId());
        assertEquals(created.getMake(), retrieved.getMake());
    }

    @Test
    @DisplayName("Test get vehicle by non-existent ID")
    void testGetVehicleByIdNotFound() {
        assertThrows(VehicleNotFoundException.class, () -> {
            vehicleService.getVehicleById(99999);
        });
    }

    @Test
    @DisplayName("Test get available vehicles")
    void testGetAvailableVehicles() throws Exception {
        // Create an available vehicle
        vehicleService.addVehicle(
                "Ford",
                "F-150",
                2023,
                Vehicle.VehicleType.TRUCK,
                "Silver",
                "TEST-9999",
                5000,
                new BigDecimal("100.00")
        );

        var vehicles = vehicleService.getAvailableVehicles();
        assertNotNull(vehicles);
        assertTrue(vehicles.size() >= 1);
    }
}

