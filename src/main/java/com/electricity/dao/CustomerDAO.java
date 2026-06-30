package com.electricity.dao;

import com.electricity.db.DBConnection;
import com.electricity.model.ElectricityBill;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * CustomerDAO class handles all database operations (CRUD) on the customer table.
 * Follows encapsulation and separations of concerns.
 */
public class CustomerDAO {

    public CustomerDAO() {
        // Automatically initialize table if not exists when DAO is instantiated
        initializeDatabase();
    }

    /**
     * Initializes the customer table if it does not exist in the database.
     */
    public static void initializeDatabase() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS customer (" +
                "customerId VARCHAR(50) PRIMARY KEY, " +
                "customerName VARCHAR(100) NOT NULL, " +
                "address VARCHAR(255), " +
                "phone VARCHAR(20) NOT NULL, " +
                "previousReading DOUBLE NOT NULL, " +
                "currentReading DOUBLE NOT NULL, " +
                "units DOUBLE NOT NULL, " +
                "bill DOUBLE NOT NULL, " +
                "billDate DATE NOT NULL" +
                ")";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createTableSQL);
        } catch (SQLException e) {
            System.err.println("Database table auto-initialization failed: " + e.getMessage());
            // We do not throw exception here so the GUI can still launch and display connection error alerts
        }
    }

    /**
     * Checks if a Customer ID already exists in the database.
     */
    public boolean isCustomerIdExists(String customerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM customer WHERE customerId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * Inserts a new customer bill record into the database.
     */
    public boolean insertCustomer(ElectricityBill bill) throws SQLException {
        String sql = "INSERT INTO customer (customerId, customerName, address, phone, previousReading, currentReading, units, bill, billDate) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bill.getCustomerId());
            pstmt.setString(2, bill.getCustomerName());
            pstmt.setString(3, bill.getAddress());
            pstmt.setString(4, bill.getPhone());
            pstmt.setDouble(5, bill.getPreviousReading());
            pstmt.setDouble(6, bill.getCurrentReading());
            pstmt.setDouble(7, bill.getUnits());
            pstmt.setDouble(8, bill.getBillAmount());
            pstmt.setDate(9, bill.getBillDate());
            
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Updates an existing customer bill record in the database.
     */
    public boolean updateCustomer(ElectricityBill bill) throws SQLException {
        String sql = "UPDATE customer SET customerName = ?, address = ?, phone = ?, previousReading = ?, currentReading = ?, units = ?, bill = ?, billDate = ? WHERE customerId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bill.getCustomerName());
            pstmt.setString(2, bill.getAddress());
            pstmt.setString(3, bill.getPhone());
            pstmt.setDouble(4, bill.getPreviousReading());
            pstmt.setDouble(5, bill.getCurrentReading());
            pstmt.setDouble(6, bill.getUnits());
            pstmt.setDouble(7, bill.getBillAmount());
            pstmt.setDate(8, bill.getBillDate());
            pstmt.setString(9, bill.getCustomerId());

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a customer bill record from the database.
     */
    public boolean deleteCustomer(String customerId) throws SQLException {
        String sql = "DELETE FROM customer WHERE customerId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Searches for a customer bill by Customer ID.
     */
    public ElectricityBill searchCustomer(String customerId) throws SQLException {
        String sql = "SELECT * FROM customer WHERE customerId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    ElectricityBill bill = new ElectricityBill();
                    bill.setCustomerId(rs.getString("customerId"));
                    bill.setCustomerName(rs.getString("customerName"));
                    bill.setAddress(rs.getString("address"));
                    bill.setPhone(rs.getString("phone"));
                    bill.setPreviousReading(rs.getDouble("previousReading"));
                    bill.setCurrentReading(rs.getDouble("currentReading"));
                    bill.setUnits(rs.getDouble("units"));
                    bill.setBillAmount(rs.getDouble("bill"));
                    bill.setBillDate(rs.getDate("billDate"));
                    return bill;
                }
            }
        }
        return null;
    }

    /**
     * Retrieves all customer bill records from the database.
     */
    public List<ElectricityBill> getAllCustomers() throws SQLException {
        List<ElectricityBill> list = new ArrayList<>();
        String sql = "SELECT * FROM customer ORDER BY customerId ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ElectricityBill bill = new ElectricityBill();
                bill.setCustomerId(rs.getString("customerId"));
                bill.setCustomerName(rs.getString("customerName"));
                bill.setAddress(rs.getString("address"));
                bill.setPhone(rs.getString("phone"));
                bill.setPreviousReading(rs.getDouble("previousReading"));
                bill.setCurrentReading(rs.getDouble("currentReading"));
                bill.setUnits(rs.getDouble("units"));
                bill.setBillAmount(rs.getDouble("bill"));
                bill.setBillDate(rs.getDate("billDate"));
                list.add(bill);
            }
        }
        return list;
    }
}
