/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.model;

/**
 *
 * @author batrisyia aliza
 */

import java.io.Serializable;

/**
 * Model bean for an authenticated platform user.
 * Serializable so it can be stored in the HttpSession.
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    // Values stored in users.role
    public static final String ROLE_ADMIN    = "WEB_MASTER";   // matches users.role in the database
    public static final String ROLE_AGENT    = "AGENT";
    public static final String ROLE_CUSTOMER = "CUSTOMER";
    public static final String ROLE_STAFF    = "STAFF";
    public static final String ROLE_DRIVER   = "DRIVER";

    // Values stored in agents.subscription_status
    public static final String SUB_ACTIVE   = "Active";
    public static final String SUB_PENDING  = "Pending Verification";
    public static final String SUB_REJECTED = "Rejected";

    private int userId;
    private String fullName;
    private String email;
    private String passwordHash;          // never copied into the session
    private String role;
    private String subscriptionStatus;    // meaningful only for AGENT

    public User() { }

    /** Dashboard path for each role. */
    public static String homePathFor(String role) {
        if (ROLE_ADMIN.equals(role)) return "/admin/dashboard.jsp";
        if (ROLE_AGENT.equals(role)) return "/agent/dashboard.jsp";
        if (ROLE_STAFF.equals(role)) return "/staff/dashboard.jsp";
        if (ROLE_DRIVER.equals(role)) return "/driver/dashboard.jsp";
        return "/customer/dashboard.jsp";
    }

    public int getUserId()                       { return userId; }
    public void setUserId(int userId)            { this.userId = userId; }

    public String getFullName()                  { return fullName; }
    public void setFullName(String fullName)     { this.fullName = fullName; }

    public String getEmail()                     { return email; }
    public void setEmail(String email)           { this.email = email; }

    public String getPasswordHash()              { return passwordHash; }
    public void setPasswordHash(String hash)     { this.passwordHash = hash; }

    public String getRole()                      { return role; }
    public void setRole(String role)             { this.role = role; }

    public String getSubscriptionStatus()        { return subscriptionStatus; }
    public void setSubscriptionStatus(String s)  { this.subscriptionStatus = s; }

    @Override
    public String toString() {                   // excludes the password hash
        return "User{userId=" + userId + ", email=" + email + ", role=" + role + "}";
    }
}