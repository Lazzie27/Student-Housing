package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection Class
 * 
 * Manages JDBC connection to the MySQL database.
 * Provides a singleton pattern to reuse connection throughout the application.
 */
public class DatabaseConnection {
    
    // Database connection credentials - MODIFY THESE FOR YOUR SYSTEM
    private static final String DB_URL = "jdbc:mysql://localhost:3306/student_housing_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "your_password_here";  // Change this!
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    private static Connection connection = null;

    /**
     * Private constructor to prevent instantiation
     */
    private DatabaseConnection() {
    }

    /**
     * Gets a database connection (singleton pattern)
     * 
     * @return Connection object if successful, null if failed
     */
    public static Connection getConnection() {
        try {
            // Load MySQL JDBC Driver
            Class.forName(DB_DRIVER);
            
            // Create connection if not already created
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("\u2713 Successfully connected to MySQL database!");
            }
            return connection;
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            System.err.println("Ensure mysql-connector-java is in your classpath.");
            e.printStackTrace();
            return null;
        } catch (SQLException e) {
            System.err.println("Failed to connect to database!");
            System.err.println("Check your DB_URL, DB_USER, and DB_PASSWORD.");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Closes the database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection:");
            e.printStackTrace();
        }
    }

    /**
     * Test the connection
     * 
     * @return true if connection is valid, false otherwise
     */
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("Connection test successful!");
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
