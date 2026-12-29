/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.util;

/**
 *
 * @author batrisyia aliza
 */

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DEVELOPMENT ONLY. Creates or resets the test accounts with BCrypt-hashed passwords.
 *
 * Run it from NetBeans: right-click this file, then Run File.
 * Every run replaces the test accounts, so you can run it as often as you like.
 * Do not run it against a production database.
 */
public class DataSeeder {

    private static final String DB_URL =
        "jdbc:mysql://localhost:3306/redanggo_db"
        + "?useSSL=false&serverTimezone=Asia/Kuala_Lumpur&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";               // XAMPP default is empty

    /** Shared password for every test account. */
    private static final String TEST_PASSWORD = "Test@1234";

    public static void main(String[] args) throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");

        // BCrypt cost 12 matches the cost used by the login code
        String hash = BCrypt.hashpw(TEST_PASSWORD, BCrypt.gensalt(12));

        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            con.setAutoCommit(false);
            try {
                System.out.println("Seeding RedangGo test accounts...");

                //        full name         email                        username        hash  role        subscription            company       
                upsert(con, "Web Master",   "admin@redanggo.my",         "admin",        hash, "WEB_MASTER", null,                   null);
                upsert(con, "Ahmad Razak",  "agent.active@redanggo.my",  "ahmad.razak",  hash, "AGENT",    "Active",               "Ocean Dreams Boat Co.");
                upsert(con, "Siti Aminah",  "agent.pending@redanggo.my", "siti.aminah",  hash, "AGENT",    "Pending Verification", "Sea Breeze Tours");
                upsert(con, "Lim Wei Ming", "agent.expired@redanggo.my", "lim.weiming",  hash, "AGENT",    "Pending Verification", "Redang Express");
                upsert(con, "Raj Kumar",    "agent.rejected@redanggo.my","raj.kumar",    hash, "AGENT",    "Rejected",             "Coral Cruise Ltd");
                upsert(con, "Nur Aisyah",   "customer@redanggo.my",      "nur.aisyah",   hash, "CUSTOMER", null,                   null);

                con.commit();
                System.out.println();
                System.out.println("Done. Password for every test account: " + TEST_PASSWORD);
            } catch (SQLException e) {
                con.rollback();
                System.err.println("Seeding failed and was rolled back: " + e.getMessage());
                throw e;
            }
        }
    }

    /**
     * Removes any existing account with this email, then inserts a fresh one.
     * Agent rows are deleted first so this works even without ON DELETE CASCADE.
     */
    private static void upsert(Connection con, String fullName, String email, String username, String hash,
                               String role, String subStatus, String company) throws SQLException {

        try (PreparedStatement del = con.prepareStatement(
                "DELETE FROM agents WHERE user_id IN (SELECT user_id FROM users WHERE email = ?)")) {
            del.setString(1, email);
            del.executeUpdate();
        }
        try (PreparedStatement del = con.prepareStatement("DELETE FROM users WHERE email = ?")) {
            del.setString(1, email);
            del.executeUpdate();
        }

        int userId;
        try (PreparedStatement ins = con.prepareStatement(
                "INSERT INTO users (full_name, email, username, password_hash, role, status) VALUES (?, ?, ?, ?, ?, 'Active')",
                Statement.RETURN_GENERATED_KEYS)) {
            ins.setString(1, fullName);
            ins.setString(2, email);
            ins.setString(3, username);
            ins.setString(4, hash);
            ins.setString(5, role);
            ins.executeUpdate();
            try (ResultSet keys = ins.getGeneratedKeys()) {
                keys.next();
                userId = keys.getInt(1);
            }
        }

        if ("AGENT".equals(role)) {
            try (PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO agents (user_id, company_name, subscription_status) VALUES (?, ?, ?)")) {
                ins.setInt(1, userId);
                ins.setString(2, company);
                ins.setString(3, subStatus);
                ins.executeUpdate();
            }
        }

        System.out.printf("  + %-9s %-30s %s%n",
                role, email, subStatus == null ? "" : "(" + subStatus + ")");
    }
}