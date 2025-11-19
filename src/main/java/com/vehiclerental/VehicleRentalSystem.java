package com.vehiclerental;

import com.vehiclerental.model.*;
import com.vehiclerental.service.*;
import com.vehiclerental.exception.*;
import com.vehiclerental.util.DatabaseConnection;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;
import java.util.logging.Level;


public class VehicleRentalSystem {
    private static final Logger logger = Logger.getLogger(VehicleRentalSystem.class.getName());
    private static Scanner scanner = new Scanner(System.in);
    private static CustomerService customerService = new CustomerService();
    private static VehicleService vehicleService = new VehicleService();
    private static RentalService rentalService = new RentalService();
    private static PaymentService paymentService = new PaymentService();
    private static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        logger.info("Starting Vehicle Rental System");


        System.out.println("Testing database connection...");
        if (!DatabaseConnection.testConnection()) {
            System.out.println("\n========================================");
            System.out.println("   DATABASE CONNECTION FAILED");
            System.out.println("========================================\n");
            System.out.println("ERROR: Cannot connect to MySQL database.\n");
            System.out.println("QUICK FIX CHECKLIST:");
            System.out.println("1. Is MySQL Server running?");
            System.out.println("   - Windows: Open Services (Win+R → services.msc)");
            System.out.println("   - Look for 'MySQL80' or 'MySQL' service");
            System.out.println("   - If stopped, right-click → Start\n");
            System.out.println("2. Check database password:");
            System.out.println("   - Edit: src/main/java/com/vehiclerental/util/DatabaseConnection.java");
            System.out.println("   - Line 19: Update DB_PASSWORD = \"your_actual_password\"\n");
            System.out.println("3. Verify database exists:");
            System.out.println("   - Run: mysql -u root -p");
            System.out.println("   - Then: SHOW DATABASES;");
            System.out.println("   - If 'vehicle_rental_system' doesn't exist:");
            System.out.println("     Run: mysql -u root -p < database/schema.sql\n");
            System.out.println("For detailed troubleshooting, see: MYSQL_CONNECTION_FIX.md\n");
            logger.severe("Database connection failed - application exiting");
            scanner.close();
            return;
        }
        System.out.println("Database connection successful!\n");

        System.out.println("========================================");
        System.out.println("   Vehicle Rental System");
        System.out.println("========================================\n");

        boolean running = true;
        while (running) {
            try {
                showMainMenu();
                int choice = getIntInput("Enter your choice: ");

                switch (choice) {
                    case 1:
                        customerMenu();
                        break;
                    case 2:
                        vehicleMenu();
                        break;
                    case 3:
                        rentalMenu();
                        break;
                    case 4:
                        paymentMenu();
                        break;
                    case 5:
                        reportMenu();
                        break;
                    case 0:
                        running = false;
                        System.out.println("Thank you for using Vehicle Rental System!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Error in main menu: " + e.getMessage(), e);
                System.out.println("An error occurred: " + e.getMessage());
            }
        }

        scanner.close();
        logger.info("Vehicle Rental System closed");
    }

    private static void showMainMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Customer Management");
        System.out.println("2. Vehicle Management");
        System.out.println("3. Rental Management");
        System.out.println("4. Payment Management");
        System.out.println("5. Reports");
        System.out.println("0. Exit");
    }


    private static void customerMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Customer Management ---");
            System.out.println("1. Register New Customer");
            System.out.println("2. View Customer by ID");
            System.out.println("3. View All Customers");
            System.out.println("4. Update Customer");
            System.out.println("5. Delete Customer");
            System.out.println("0. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        registerCustomer();
                        break;
                    case 2:
                        viewCustomerById();
                        break;
                    case 3:
                        viewAllCustomers();
                        break;
                    case 4:
                        updateCustomer();
                        break;
                    case 5:
                        deleteCustomer();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                logger.log(Level.WARNING, "Error in customer menu: " + e.getMessage(), e);
            }
        }
    }

    private static void registerCustomer() throws Exception {
        System.out.println("\n--- Register New Customer ---");
        String name = getStringInput("Enter name: ");
        String email = getStringInput("Enter email: ");
        String phone = getStringInput("Enter phone: ");
        String address = getStringInput("Enter address: ");
        String licenseNumber = getStringInput("Enter license number: ");
        LocalDate dateOfBirth = getDateInput("Enter date of birth (yyyy-MM-dd): ");

        Customer customer = customerService.registerCustomer(name, email, phone, address, licenseNumber, dateOfBirth);
        System.out.println("Customer registered successfully! Customer ID: " + customer.getCustomerId());
    }

    private static void viewCustomerById() throws Exception {
        int customerId = getIntInput("Enter customer ID: ");
        Customer customer = customerService.getCustomerById(customerId);
        System.out.println("\nCustomer Details:");
        System.out.println(customer);
    }

    private static void viewAllCustomers() throws Exception {
        List<Customer> customers = customerService.getAllCustomers();
        System.out.println("\n--- All Customers ---");
        for (Customer customer : customers) {
            System.out.println("ID: " + customer.getCustomerId() + " | Name: " + customer.getName() +
                    " | Email: " + customer.getEmail() + " | Status: " + customer.getStatus());
        }
    }

    private static void updateCustomer() throws Exception {
        int customerId = getIntInput("Enter customer ID to update: ");
        Customer customer = customerService.getCustomerById(customerId);

        System.out.println("Current details: " + customer);
        System.out.println("Enter new details (press Enter to keep current value):");

        String name = getStringInput("Name [" + customer.getName() + "]: ");
        if (!name.isEmpty()) customer.setName(name);

        String email = getStringInput("Email [" + customer.getEmail() + "]: ");
        if (!email.isEmpty()) customer.setEmail(email);

        String phone = getStringInput("Phone [" + customer.getPhone() + "]: ");
        if (!phone.isEmpty()) customer.setPhone(phone);

        customerService.updateCustomer(customer);
        System.out.println("Customer updated successfully!");
    }

    private static void deleteCustomer() throws Exception {
        int customerId = getIntInput("Enter customer ID to delete: ");
        customerService.deleteCustomer(customerId);
        System.out.println("Customer deleted successfully!");
    }


    private static void vehicleMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Vehicle Management ---");
            System.out.println("1. Add New Vehicle");
            System.out.println("2. View Vehicle by ID");
            System.out.println("3. View All Vehicles");
            System.out.println("4. View Available Vehicles");
            System.out.println("5. Search Vehicles by Type");
            System.out.println("6. Update Vehicle");
            System.out.println("7. Delete Vehicle");
            System.out.println("0. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        addVehicle();
                        break;
                    case 2:
                        viewVehicleById();
                        break;
                    case 3:
                        viewAllVehicles();
                        break;
                    case 4:
                        viewAvailableVehicles();
                        break;
                    case 5:
                        searchVehiclesByType();
                        break;
                    case 6:
                        updateVehicle();
                        break;
                    case 7:
                        deleteVehicle();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                logger.log(Level.WARNING, "Error in vehicle menu: " + e.getMessage(), e);
            }
        }
    }

    private static void addVehicle() throws Exception {
        System.out.println("\n--- Add New Vehicle ---");
        String make = getStringInput("Enter make: ");
        String model = getStringInput("Enter model: ");
        int year = getIntInput("Enter year: ");

        System.out.println("Vehicle Types: SEDAN, SUV, TRUCK, MOTORCYCLE, VAN, COUPE");
        String typeStr = getStringInput("Enter type: ").toUpperCase();
        Vehicle.VehicleType type = Vehicle.VehicleType.valueOf(typeStr);

        String color = getStringInput("Enter color: ");
        String licensePlate = getStringInput("Enter license plate: ");
        int mileage = getIntInput("Enter mileage: ");
        BigDecimal price = getBigDecimalInput("Enter daily rental price: ");

        Vehicle vehicle = vehicleService.addVehicle(make, model, year, type, color, licensePlate, mileage, price);
        System.out.println("Vehicle added successfully! Vehicle ID: " + vehicle.getVehicleId());
    }

    private static void viewVehicleById() throws Exception {
        int vehicleId = getIntInput("Enter vehicle ID: ");
        Vehicle vehicle = vehicleService.getVehicleById(vehicleId);
        System.out.println("\nVehicle Details:");
        System.out.println(vehicle);
    }

    private static void viewAllVehicles() throws Exception {
        List<Vehicle> vehicles = vehicleService.getAllVehicles();
        System.out.println("\n--- All Vehicles ---");
        for (Vehicle vehicle : vehicles) {
            System.out.println("ID: " + vehicle.getVehicleId() + " | " + vehicle.getMake() + " " +
                    vehicle.getModel() + " | Price: $" + vehicle.getDailyRentalPrice() +
                    "/day | Status: " + vehicle.getStatus());
        }
    }

    private static void viewAvailableVehicles() throws Exception {
        List<Vehicle> vehicles = vehicleService.getAvailableVehicles();
        System.out.println("\n--- Available Vehicles ---");
        for (Vehicle vehicle : vehicles) {
            System.out.println("ID: " + vehicle.getVehicleId() + " | " + vehicle.getMake() + " " +
                    vehicle.getModel() + " | Price: $" + vehicle.getDailyRentalPrice() + "/day");
        }
    }

    private static void searchVehiclesByType() throws Exception {
        System.out.println("Vehicle Types: SEDAN, SUV, TRUCK, MOTORCYCLE, VAN, COUPE");
        String typeStr = getStringInput("Enter vehicle type: ").toUpperCase();
        Vehicle.VehicleType type = Vehicle.VehicleType.valueOf(typeStr);

        List<Vehicle> vehicles = vehicleService.getVehiclesByType(type);
        System.out.println("\n--- Vehicles of Type: " + type + " ---");
        for (Vehicle vehicle : vehicles) {
            System.out.println("ID: " + vehicle.getVehicleId() + " | " + vehicle.getMake() + " " +
                    vehicle.getModel() + " | Price: $" + vehicle.getDailyRentalPrice() + "/day");
        }
    }

    private static void updateVehicle() throws Exception {
        int vehicleId = getIntInput("Enter vehicle ID to update: ");
        Vehicle vehicle = vehicleService.getVehicleById(vehicleId);

        System.out.println("Current details: " + vehicle);
        System.out.println("Enter new details (press Enter to keep current value):");

        BigDecimal price = getBigDecimalInput("Daily rental price [" + vehicle.getDailyRentalPrice() + "]: ");
        if (price != null) vehicle.setDailyRentalPrice(price);

        String statusStr = getStringInput("Status [AVAILABLE/RENTED/MAINTENANCE] [" + vehicle.getStatus() + "]: ");
        if (!statusStr.isEmpty()) {
            vehicle.setStatus(Vehicle.VehicleStatus.valueOf(statusStr.toUpperCase()));
        }

        vehicleService.updateVehicle(vehicle);
        System.out.println("Vehicle updated successfully!");
    }

    private static void deleteVehicle() throws Exception {
        int vehicleId = getIntInput("Enter vehicle ID to delete: ");
        vehicleService.deleteVehicle(vehicleId);
        System.out.println("Vehicle deleted successfully!");
    }

    private static void rentalMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Rental Management ---");
            System.out.println("1. Create Rental Booking");
            System.out.println("2. View Rental by ID");
            System.out.println("3. View All Rentals");
            System.out.println("4. View Active Rentals");
            System.out.println("5. View Rentals by Customer");
            System.out.println("6. Cancel Rental");
            System.out.println("7. Extend Rental");
            System.out.println("8. Return Vehicle");
            System.out.println("0. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        createRental();
                        break;
                    case 2:
                        viewRentalById();
                        break;
                    case 3:
                        viewAllRentals();
                        break;
                    case 4:
                        viewActiveRentals();
                        break;
                    case 5:
                        viewRentalsByCustomer();
                        break;
                    case 6:
                        cancelRental();
                        break;
                    case 7:
                        extendRental();
                        break;
                    case 8:
                        returnVehicle();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                logger.log(Level.WARNING, "Error in rental menu: " + e.getMessage(), e);
            }
        }
    }

    private static void createRental() throws Exception {
        System.out.println("\n--- Create Rental Booking ---");
        int customerId = getIntInput("Enter customer ID: ");
        int vehicleId = getIntInput("Enter vehicle ID: ");
        LocalDate startDate = getDateInput("Enter start date (yyyy-MM-dd): ");
        LocalDate endDate = getDateInput("Enter end date (yyyy-MM-dd): ");
        String pickupLocation = getStringInput("Enter pickup location: ");
        String dropoffLocation = getStringInput("Enter dropoff location: ");

        Rental rental = rentalService.createRental(customerId, vehicleId, startDate, endDate, pickupLocation, dropoffLocation);
        System.out.println("Rental created successfully! Rental ID: " + rental.getRentalId());
        System.out.println("Total Cost: $" + rental.getTotalCost());
    }

    private static void viewRentalById() throws Exception {
        int rentalId = getIntInput("Enter rental ID: ");
        Rental rental = rentalService.getRentalById(rentalId);
        System.out.println("\nRental Details:");
        System.out.println(rental);
    }

    private static void viewAllRentals() throws Exception {
        List<Rental> rentals = rentalService.getAllRentals();
        System.out.println("\n--- All Rentals ---");
        for (Rental rental : rentals) {
            System.out.println("ID: " + rental.getRentalId() + " | Customer: " + rental.getCustomerId() +
                    " | Vehicle: " + rental.getVehicleId() + " | Status: " + rental.getStatus() +
                    " | Cost: $" + rental.getTotalCost());
        }
    }

    private static void viewActiveRentals() throws Exception {
        List<Rental> rentals = rentalService.getActiveRentals();
        System.out.println("\n--- Active Rentals ---");
        for (Rental rental : rentals) {
            System.out.println("ID: " + rental.getRentalId() + " | Customer: " + rental.getCustomerId() +
                    " | Vehicle: " + rental.getVehicleId() + " | End Date: " + rental.getEndDate());
        }
    }

    private static void viewRentalsByCustomer() throws Exception {
        int customerId = getIntInput("Enter customer ID: ");
        List<Rental> rentals = rentalService.getRentalsByCustomerId(customerId);
        System.out.println("\n--- Rentals for Customer " + customerId + " ---");
        for (Rental rental : rentals) {
            System.out.println("ID: " + rental.getRentalId() + " | Vehicle: " + rental.getVehicleId() +
                    " | Status: " + rental.getStatus() + " | Cost: $" + rental.getTotalCost());
        }
    }

    private static void cancelRental() throws Exception {
        int rentalId = getIntInput("Enter rental ID to cancel: ");
        rentalService.cancelRental(rentalId);
        System.out.println("Rental cancelled successfully!");
    }

    private static void extendRental() throws Exception {
        int rentalId = getIntInput("Enter rental ID to extend: ");
        LocalDate newEndDate = getDateInput("Enter new end date (yyyy-MM-dd): ");
        Rental rental = rentalService.extendRental(rentalId, newEndDate);
        System.out.println("Rental extended successfully! New total cost: $" + rental.getTotalCost());
    }

    private static void returnVehicle() throws Exception {
        System.out.println("\n--- Return Vehicle ---");
        int rentalId = getIntInput("Enter rental ID: ");
        LocalDate returnDate = getDateInput("Enter return date (yyyy-MM-dd) or press Enter for today: ");
        if (returnDate == null) returnDate = LocalDate.now();
        int returnMileage = getIntInput("Enter return mileage: ");
        String fuelLevel = getStringInput("Enter fuel level: ");
        String damageReport = getStringInput("Enter damage report (if any): ");

        Rental rental = rentalService.returnVehicle(rentalId, returnDate, returnMileage, fuelLevel, damageReport);
        System.out.println("Vehicle returned successfully!");
        System.out.println("Total Cost: $" + rental.getTotalCost());
        if (rental.getLateFee().compareTo(BigDecimal.ZERO) > 0) {
            System.out.println("Late Fee: $" + rental.getLateFee());
        }
    }


    private static void paymentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Payment Management ---");
            System.out.println("1. Process Payment");
            System.out.println("2. View Payment by ID");
            System.out.println("3. View Payments by Rental");
            System.out.println("4. View All Payments");
            System.out.println("0. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        processPayment();
                        break;
                    case 2:
                        viewPaymentById();
                        break;
                    case 3:
                        viewPaymentsByRental();
                        break;
                    case 4:
                        viewAllPayments();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                logger.log(Level.WARNING, "Error in payment menu: " + e.getMessage(), e);
            }
        }
    }

    private static void processPayment() throws Exception {
        System.out.println("\n--- Process Payment ---");
        int rentalId = getIntInput("Enter rental ID: ");
        BigDecimal amount = getBigDecimalInput("Enter payment amount: ");

        System.out.println("Payment Methods: CASH, CREDIT_CARD, DEBIT_CARD, ONLINE");
        String methodStr = getStringInput("Enter payment method: ").toUpperCase();
        Payment.PaymentMethod method = Payment.PaymentMethod.valueOf(methodStr);

        Payment payment = paymentService.processPayment(rentalId, amount, method);
        System.out.println("Payment processed successfully! Payment ID: " + payment.getPaymentId());
        System.out.println("Transaction ID: " + payment.getTransactionId());
    }

    private static void viewPaymentById() throws Exception {
        int paymentId = getIntInput("Enter payment ID: ");
        Payment payment = paymentService.getPaymentById(paymentId);
        if (payment != null) {
            System.out.println("\nPayment Details:");
            System.out.println(payment);
        } else {
            System.out.println("Payment not found.");
        }
    }

    private static void viewPaymentsByRental() throws Exception {
        int rentalId = getIntInput("Enter rental ID: ");
        List<Payment> payments = paymentService.getPaymentsByRentalId(rentalId);
        BigDecimal total = paymentService.getTotalPaymentsByRentalId(rentalId);
        System.out.println("\n--- Payments for Rental " + rentalId + " ---");
        for (Payment payment : payments) {
            System.out.println("ID: " + payment.getPaymentId() + " | Amount: $" + payment.getAmount() +
                    " | Method: " + payment.getPaymentMethod() + " | Date: " + payment.getPaymentDate());
        }
        System.out.println("Total Paid: $" + total);
    }

    private static void viewAllPayments() throws Exception {
        List<Payment> payments = paymentService.getAllPayments();
        System.out.println("\n--- All Payments ---");
        for (Payment payment : payments) {
            System.out.println("ID: " + payment.getPaymentId() + " | Rental: " + payment.getRentalId() +
                    " | Amount: $" + payment.getAmount() + " | Method: " + payment.getPaymentMethod());
        }
    }


    private static void reportMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Reports ---");
            System.out.println("1. Available Vehicles Report");
            System.out.println("2. Active Rentals Report");
            System.out.println("0. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        availableVehiclesReport();
                        break;
                    case 2:
                        activeRentalsReport();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                logger.log(Level.WARNING, "Error in report menu: " + e.getMessage(), e);
            }
        }
    }

    private static void availableVehiclesReport() throws Exception {
        List<Vehicle> vehicles = vehicleService.getAvailableVehicles();
        System.out.println("\n--- Available Vehicles Report ---");
        System.out.println("Total Available: " + vehicles.size());
        for (Vehicle vehicle : vehicles) {
            System.out.println("ID: " + vehicle.getVehicleId() + " | " + vehicle.getMake() + " " +
                    vehicle.getModel() + " (" + vehicle.getYear() + ") | " + vehicle.getType() +
                    " | Price: $" + vehicle.getDailyRentalPrice() + "/day");
        }
    }

    private static void activeRentalsReport() throws Exception {
        List<Rental> rentals = rentalService.getActiveRentals();
        System.out.println("\n--- Active Rentals Report ---");
        System.out.println("Total Active Rentals: " + rentals.size());
        BigDecimal totalRevenue = BigDecimal.ZERO;
        for (Rental rental : rentals) {
            System.out.println("ID: " + rental.getRentalId() + " | Customer: " + rental.getCustomerId() +
                    " | Vehicle: " + rental.getVehicleId() + " | Start: " + rental.getStartDate() +
                    " | End: " + rental.getEndDate() + " | Cost: $" + rental.getTotalCost());
            totalRevenue = totalRevenue.add(rental.getTotalCost());
        }
        System.out.println("Total Revenue from Active Rentals: $" + totalRevenue);
    }


    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    private static BigDecimal getBigDecimalInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) return null;
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid decimal number.");
            }
        }
    }

    private static LocalDate getDateInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) return null;
                return LocalDate.parse(input, dateFormatter);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd (e.g., 2024-01-15)");
            }
        }
    }
}


