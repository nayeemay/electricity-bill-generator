package com.electricity.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Handles database connectivity to MySQL for the Electricity Bill Generator.
 */
public class DBConnection {
    // Default connection parameters
    private static final String URL = "jdbc:mysql://localhost:3306/electricitydb?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "password"; // Modify as per user's MySQL root password

    /**
     * Establishes and returns a Connection to the MySQL database.
     * @return Connection object
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Load the MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found in classpath. Make sure mysql-connector-j jar is present.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
