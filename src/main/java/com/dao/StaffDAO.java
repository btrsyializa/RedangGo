package com.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access for UC-002 (agent manages Staff and Driver accounts).
 * Every query that changes an account checks that it belongs to the agent.
 * All queries use PreparedStatement.
 */
public class StaffDAO {

    private static final String DB_URL =
        "jdbc:mysql://localhost:3306/redanggo_db"
        + "?useSSL=false&serverTimezone=Asia/Kuala_Lumpur&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /** One Staff or Driver account, as shown in the agent's list. */
    public static class Member {
        private final int userId;
        private final String fullName;
        private final String email;
        private final String username;
        private final String phone;
        private final String role;
        private final String status;

        public Member(int userId, String fullName, String email, String username,
                      String phone, String role, String status) {
            this.userId = userId;
            this.fullName = fullName;
            this.email = email;
            this.username = username;
            this.phone = phone;
            this.role = role;
            this.status = status;
        }

        public int getUserId()      { return userId; }
        public String getFullName() { return fullName; }
        public String getEmail()    { return email; }
        public String getUsername() { return username; }
        public String getPhone()    { return phone; }
        public String getRole()     { return role; }
        public String getStatus()   { return status; }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    /** Lists the Staff and Driver accounts that belong to one agent. */
    public List<Member> listForAgent(int agentUserId) throws SQLException {
        String sql =
            "SELECT u.user_id, u.full_name, u.email, u.username, u.phone, u.role, u.status "
          + "FROM users u JOIN staff s ON s.user_id = u.user_id WHERE s.agent_user_id = ? "
          + "UNION ALL "
          + "SELECT u.user_id, u.full_name, u.email, u.username, u.phone, u.role, u.status "
          + "FROM users u JOIN drivers d ON d.user_id = u.user_id WHERE d.agent_user_id = ? "
          + "ORDER BY full_name";
        List<Member> list = new ArrayList<>();
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, agentUserId);
            ps.setInt(2, agentUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Member(rs.getInt("user_id"), rs.getString("full_name"),
                            rs.getString("email"), rs.getString("username"), rs.getString("phone"),
                            rs.getString("role"), rs.getString("status")));
                }
            }
        }
        return list;
    }

    /** True if another user already has this email or username. Pass 0 as exceptUserId for a new account. */
    public boolean emailTaken(String email, int exceptUserId) throws SQLException {
        return taken("SELECT 1 FROM users WHERE email = ? AND user_id <> ?", email, exceptUserId);
    }

    public boolean usernameTaken(String username, int exceptUserId) throws SQLException {
        return taken("SELECT 1 FROM users WHERE username = ? AND user_id <> ?", username, exceptUserId);
    }

    private boolean taken(String sql, String value, int exceptUserId) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            ps.setInt(2, exceptUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Creates the users row and the staff or drivers row in one transaction.
     * @param role "STAFF" or "DRIVER"
     * @return the new user_id
     */
    public int create(int agentUserId, String fullName, String email, String username,
                      String phone, String role, String passwordHash) throws SQLException {
        try (Connection con = getConnection()) {
            con.setAutoCommit(false);
            try {
                int userId;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO users (full_name, email, username, phone, password_hash, role, status) "
                      + "VALUES (?, ?, ?, ?, ?, ?, 'Active')", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, fullName);
                    ps.setString(2, email);
                    ps.setString(3, username);
                    ps.setString(4, phone);
                    ps.setString(5, passwordHash);
                    ps.setString(6, role);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No user_id was returned after insert.");
                        }
                        userId = keys.getInt(1);
                    }
                }
                String linkSql = "STAFF".equals(role)
                        ? "INSERT INTO staff (user_id, agent_user_id) VALUES (?, ?)"
                        : "INSERT INTO drivers (user_id, agent_user_id) VALUES (?, ?)";
                try (PreparedStatement ps = con.prepareStatement(linkSql)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, agentUserId);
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

    /** @return "STAFF" or "DRIVER" if the account belongs to this agent, otherwise null. */
    public String roleOwnedBy(int userId, int agentUserId) throws SQLException {
        try (Connection con = getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT 1 FROM staff WHERE user_id = ? AND agent_user_id = ?")) {
                ps.setInt(1, userId);
                ps.setInt(2, agentUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return "STAFF";
                }
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT 1 FROM drivers WHERE user_id = ? AND agent_user_id = ?")) {
                ps.setInt(1, userId);
                ps.setInt(2, agentUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return "DRIVER";
                }
            }
            return null;
        }
    }

    /** Updates the contact details of an account that belongs to this agent. */
    public boolean updateDetails(int userId, int agentUserId, String fullName,
                                 String email, String phone) throws SQLException {
        if (roleOwnedBy(userId, agentUserId) == null) return false;
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE users SET full_name = ?, email = ?, phone = ? WHERE user_id = ?")) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setInt(4, userId);
            return ps.executeUpdate() == 1;
        }
    }

    /** Sets an account to "Active" or "Inactive". Inactive accounts cannot log in (FR-009). */
    public boolean setStatus(int userId, int agentUserId, String status) throws SQLException {
        if (roleOwnedBy(userId, agentUserId) == null) return false;
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE users SET status = ? WHERE user_id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        }
    }
}
