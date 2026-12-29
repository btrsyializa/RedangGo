/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.dao;

/**
 *
 * @author batrisyia aliza
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Data access for customer registration. All queries use PreparedStatement.
 * The password must already be hashed with BCrypt before it reaches this class.
 */
public class CustomerDAO {

    private static final String DB_URL =
        "jdbc:mysql://localhost:3306/redanggo_db"
        + "?useSSL=false&serverTimezone=Asia/Kuala_Lumpur&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";            // XAMPP default is empty

    private static final String EMAIL_EXISTS_SQL    = "SELECT 1 FROM users WHERE email = ?";
    private static final String USERNAME_EXISTS_SQL = "SELECT 1 FROM users WHERE username = ?";

    private static final String INSERT_USER_SQL =
        "INSERT INTO users (full_name, email, username, phone, password_hash, role, status) "
      + "VALUES (?, ?, ?, ?, ?, 'CUSTOMER', 'Active')";

    private static final String INSERT_CUSTOMER_SQL =
        "INSERT INTO customer (user_id, ic_passport_last4, emergency_contact) "
      + "VALUES (?, ?, ?)";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    public boolean emailExists(String email) throws SQLException {
        return exists(EMAIL_EXISTS_SQL, email);
    }

    public boolean usernameExists(String username) throws SQLException {
        return exists(USERNAME_EXISTS_SQL, username);
    }

    private boolean exists(String sql, String value) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Saves the users row and the customer row in one transaction.
     * If either insert fails, both are rolled back.
     *
     * @return the new user_id
     */
    public int registerCustomer(String fullName, String email, String username, String phone,
                                String passwordHash, String icPassportNo,
                                String emergencyName, String emergencyPhone) throws SQLException {
        try (Connection con = getConnection()) {
            con.setAutoCommit(false);
            try {
                int userId;
                try (PreparedStatement ps = con.prepareStatement(INSERT_USER_SQL,
                                                                 Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, fullName);
                    ps.setString(2, email);
                    ps.setString(3, username);
                    ps.setString(4, phone);
                    ps.setString(5, passwordHash);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No user_id was returned after insert.");
                        }
                        userId = keys.getInt(1);
                    }
                }
                // FR-011 and NFR-002: only the last four characters of the IC or passport are stored.
                String icLast4 = icPassportNo.length() <= 4
                        ? icPassportNo
                        : icPassportNo.substring(icPassportNo.length() - 4);
                // The database keeps one emergency contact field, so name and phone are combined.
                String emergencyContact = emergencyName + " (" + emergencyPhone + ")";
                try (PreparedStatement ps = con.prepareStatement(INSERT_CUSTOMER_SQL)) {
                    ps.setInt(1, userId);
                    ps.setString(2, icLast4);
                    ps.setString(3, emergencyContact);
                    ps.executeUpdate();
                }
                con.commit();
                return userId;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}