/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.dao;

/**
 *
 * @author batrisyia aliza
 */

import com.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data access for authentication. All queries use PreparedStatement.
 * Passwords are verified with BCrypt.
 */
public class UserDAO {

    private static final String DB_URL =
        "jdbc:mysql://localhost:3306/redanggo_db"
        + "?useSSL=false&serverTimezone=Asia/Kuala_Lumpur&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";            // XAMPP default is empty

    /** Checked when the email is unknown, so response time matches a wrong password. */
    private static final String DUMMY_HASH =
        BCrypt.hashpw("dummy-password-for-timing", BCrypt.gensalt(12));

    /** LEFT JOIN keeps admins and customers, who have no agents row. */
    private static final String LOGIN_SQL =
        "SELECT u.user_id, u.full_name, u.email, u.password_hash, u.role, a.subscription_status "
      + "FROM users u LEFT JOIN agents a ON a.user_id = u.user_id "
      + "WHERE u.username = ? AND u.status = 'Active'";

    private static final String SUBSCRIPTION_SQL =
        "SELECT subscription_status FROM agents WHERE user_id = ?";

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

    /**
     * @return the User (without password hash) if the credentials are valid, otherwise null
     */
    public User authenticate(String username, String rawPassword) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(LOGIN_SQL)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    BCrypt.checkpw(rawPassword, DUMMY_HASH);   // equalise timing
                    return null;
                }

                String storedHash = rs.getString("password_hash");
                if (storedHash == null || !BCrypt.checkpw(rawPassword, storedHash)) {
                    return null;
                }

                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setFullName(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));

                if (User.ROLE_AGENT.equals(user.getRole())) {
                    String status = rs.getString("subscription_status");
                    user.setSubscriptionStatus(status == null ? User.SUB_PENDING : status);
                }
                return user;
            }
        }
    }

    /** Re-reads an agent's subscription status. Used by AuthFilter on every agent request. */
    public String findSubscriptionStatus(int userId) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(SUBSCRIPTION_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return User.SUB_PENDING;
                String status = rs.getString(1);
                return status == null ? User.SUB_PENDING : status;
            }
        }
    }
    
    /** The subscription status of the agent that owns this staff account. Used by AuthFilter. */
    public String findAgentStatusForStaff(int staffUserId) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT a.subscription_status FROM staff s JOIN agents a ON a.user_id = s.agent_user_id "
                   + "WHERE s.user_id = ?")) {
            ps.setInt(1, staffUserId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return User.SUB_PENDING;
                String status = rs.getString(1);
                return status == null ? User.SUB_PENDING : status;
            }
        }
    }

    /** Returns true only if the account exists and is still active. */
    public boolean isUserActive(int userId) throws SQLException {
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT status FROM users WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && "Active".equals(rs.getString(1));
            }
        }
    }
}