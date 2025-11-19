package com.vehiclerental.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Database connection utility class
 * Handles MySQL database connections
 */
public class DatabaseConnection {
    private static final Logger logger = Logger.getLogger(DatabaseConnection.class.getName());

    // Database configuration - update these values according to your MySQL setup
    private static final String DB_URL = "jdbc:mysql://localhost:3306/vehicle_rental_system?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "Mohammad@1"; // Change this to your MySQL password
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    private static final int CONNECTION_TIMEOUT = 5000; // 5 seconds

    static {
        try {
            Class.forName(DRIVER_CLASS);
            logger.info("MySQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            logger.severe("Failed to load MySQL JDBC Driver: " + e.getMessage());
            throw new RuntimeException("Database driver not found", e);
        }
    }

    /**
     * Get a database connection
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Check if MySQL server is reachable before attempting connection
            DriverManager.setLoginTimeout(CONNECTION_TIMEOUT / 1000); // Convert to seconds

            Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            logger.info("Database connection established successfully");
            return connection;
        } catch (SQLException e) {
            String errorMessage = formatConnectionErrorMessage(e);
            logger.log(Level.SEVERE, errorMessage, e);
            throw new SQLException(errorMessage, e);
        }
    }

    /**
     * Format connection error message with helpful troubleshooting tips
     * @param e SQLException
     * @return Formatted error message
     */
    private static String formatConnectionErrorMessage(SQLException e) {
        StringBuilder message = new StringBuilder();
        message.append("Failed to establish database connection.\n");
        message.append("Error: ").append(e.getMessage()).append("\n\n");
        message.append("TROUBLESHOOTING STEPS:\n");
        message.append("1. Check if MySQL Server is running:\n");
        message.append("   - Windows: Open Services (services.msc) and verify MySQL service is running\n");
        message.append("   - Or use command: net start MySQL80 (or your MySQL service name)\n");
        message.append("2. Verify connection settings in DatabaseConnection.java:\n");
        message.append("   - Host: localhost\n");
        message.append("   - Port: 3306\n");
        message.append("   - Database: vehicle_rental_system\n");
        message.append("   - Username: ").append(DB_USERNAME).append("\n");
        message.append("   - Password: [Check your MySQL root password]\n");
        message.append("3. Test MySQL connection manually:\n");
        message.append("   mysql -u ").append(DB_USERNAME).append(" -p -h localhost\n");
        message.append("4. Verify database exists:\n");
        message.append("   mysql> SHOW DATABASES;\n");
        message.append("5. If database doesn't exist, run: mysql -u root -p < database/schema.sql\n");

        if (e.getMessage().contains("Communications link failure")) {
            message.append("\nThis error usually means:\n");
            message.append("- MySQL server is not running\n");
            message.append("- Firewall is blocking port 3306\n");
            message.append("- MySQL server is on a different port\n");
        }

        return message.toString();
    }

    /**
     * Close a database connection
     * @param connection Connection to close
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                logger.info("Database connection closed successfully");
            } catch (SQLException e) {
                logger.log(Level.WARNING, "Error closing database connection: " + e.getMessage(), e);
            }
        }
    }

    /**
     * Test database connection
     * @return true if connection successful, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database connection test failed: " + e.getMessage(), e);
            return false;
        }
    }
}

