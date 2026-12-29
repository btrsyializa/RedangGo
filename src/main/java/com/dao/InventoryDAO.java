package com.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access for UC-005 (boat inventory, maintained by Staff).
 * Every query is scoped to one agent, so a staff member can only change boats of their own agent.
 * All queries use PreparedStatement.
 */
public class InventoryDAO {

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

    /** One boat, as shown in the boat list. */
    public static class Boat {
        private final int boatId;
        private final String boatName;
        private final String registrationNo;
        private final String boatType;
        private final int maxCapacity;
        private final Integer perSeatQuota;
        private final Double flatRate;
        private final Integer maxPax;

        public Boat(int boatId, String boatName, String registrationNo, String boatType,
                    int maxCapacity, Integer perSeatQuota, Double flatRate, Integer maxPax) {
            this.boatId = boatId;
            this.boatName = boatName;
            this.registrationNo = registrationNo;
            this.boatType = boatType;
            this.maxCapacity = maxCapacity;
            this.perSeatQuota = perSeatQuota;
            this.flatRate = flatRate;
            this.maxPax = maxPax;
        }

        public int getBoatId()             { return boatId; }
        public String getBoatName()        { return boatName; }
        public String getRegistrationNo()  { return registrationNo; }
        public String getBoatType()        { return boatType; }
        public int getMaxCapacity()        { return maxCapacity; }
        public Integer getPerSeatQuota()   { return perSeatQuota; }
        public Double getFlatRate()        { return flatRate; }
        public Integer getMaxPax()         { return maxPax; }
        public boolean isPrivate()         { return "PRIVATE_CHARTER".equals(boatType); }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    /** The agent_id of the agent that owns the account. Works for AGENT and STAFF users. */
    public Integer agentIdForAgentUser(int userId) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT agent_id FROM agents WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    public Integer agentIdForStaffUser(int staffUserId) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT a.agent_id FROM staff s JOIN agents a ON a.user_id = s.agent_user_id "
                   + "WHERE s.user_id = ?")) {
            ps.setInt(1, staffUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    public List<Boat> listForAgent(int agentId) throws SQLException {
        List<Boat> list = new ArrayList<>();
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT boat_id, boat_name, registration_no, boat_type, max_capacity, "
                   + "per_seat_quota, flat_rate, max_pax FROM boats WHERE agent_id = ? ORDER BY boat_name")) {
            ps.setInt(1, agentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int quota = rs.getInt("per_seat_quota");
                    Integer perSeatQuota = rs.wasNull() ? null : quota;
                    double rate = rs.getDouble("flat_rate");
                    Double flatRate = rs.wasNull() ? null : rate;
                    int pax = rs.getInt("max_pax");
                    Integer maxPax = rs.wasNull() ? null : pax;
                    list.add(new Boat(rs.getInt("boat_id"), rs.getString("boat_name"),
                            rs.getString("registration_no"), rs.getString("boat_type"),
                            rs.getInt("max_capacity"), perSeatQuota, flatRate, maxPax));
                }
            }
        }
        return list;
    }

    public boolean registrationTaken(String registrationNo) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM boats WHERE registration_no = ?")) {
            ps.setString(1, registrationNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** FR-019: standard per-seat boat with a seat capacity and a per-seat quota. */
    public void createStandard(int agentId, String name, String registrationNo,
                               int capacity, int quota) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO boats (agent_id, boat_name, registration_no, boat_type, max_capacity, "
                   + "per_seat_quota, flat_rate, max_pax) VALUES (?, ?, ?, 'STANDARD', ?, ?, NULL, NULL)")) {
            ps.setInt(1, agentId);
            ps.setString(2, name);
            ps.setString(3, registrationNo);
            ps.setInt(4, capacity);
            ps.setInt(5, quota);
            ps.executeUpdate();
        }
    }

    /** FR-020: private charter boat, fixed at 12 passengers, with a flat rate. */
    public void createPrivate(int agentId, String name, String registrationNo, double flatRate) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO boats (agent_id, boat_name, registration_no, boat_type, max_capacity, "
                   + "per_seat_quota, flat_rate, max_pax) VALUES (?, ?, ?, 'PRIVATE_CHARTER', 12, NULL, ?, 12)")) {
            ps.setInt(1, agentId);
            ps.setString(2, name);
            ps.setString(3, registrationNo);
            ps.setDouble(4, flatRate);
            ps.executeUpdate();
        }
    }

    /** FR-021: changes the seat quota of a standard boat that belongs to this agent. */
    public boolean updateQuota(int boatId, int agentId, int quota) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE boats SET per_seat_quota = ? WHERE boat_id = ? AND agent_id = ? "
                   + "AND boat_type = 'STANDARD' AND ? BETWEEN 1 AND max_capacity")) {
            ps.setInt(1, quota);
            ps.setInt(2, boatId);
            ps.setInt(3, agentId);
            ps.setInt(4, quota);
            return ps.executeUpdate() == 1;
        }
    }
}
