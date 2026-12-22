package com.controller;

import com.dao.CustomerDAO;
import com.model.User;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * GET  /register : shows the customer registration form.
 * POST /register : validates the form, saves the customer, then redirects to login.
 *
 * Field errors are returned in the request attribute "fieldErrors", keyed by
 * the input name. The key "form" holds a general error.
 */
@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(RegisterServlet.class.getName());

    private static final Pattern EMAIL    = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_.]{3,50}$");
    private static final Pattern PHONE    = Pattern.compile("^[0-9+\\-\\s]{7,20}$");

    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        User existing = (session == null) ? null : (User) session.getAttribute("loggedUser");
        if (existing != null) {
            resp.sendRedirect(req.getContextPath() + User.homePathFor(existing.getRole()));
            return;
        }
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String ctx = req.getContextPath();

        String fullName       = trim(req.getParameter("fullName"));
        String email          = trim(req.getParameter("email")).toLowerCase(Locale.ROOT);
        String username       = trim(req.getParameter("username")).toLowerCase(Locale.ROOT);
        String phone          = trim(req.getParameter("phone"));
        String password       = req.getParameter("password");          // not trimmed
        String icPassportNo   = trim(req.getParameter("icPassportNo"));
        String emergencyName  = trim(req.getParameter("emergencyName"));
        String emergencyPhone = trim(req.getParameter("emergencyPhone"));

        Map<String, String> errors = new LinkedHashMap<>();

        // 1. Field checks (no database access yet)
        if (fullName.isEmpty() || fullName.length() > 100) {
            errors.put("fullName", "Please enter your full name (up to 100 characters).");
        }
        if (email.isEmpty() || email.length() > 100 || !EMAIL.matcher(email).matches()) {
            errors.put("email", "Please enter a valid email address.");
        }
        if (!USERNAME.matcher(username).matches()) {
            errors.put("username", "Use 3 to 50 letters, numbers, dots or underscores.");
        }
        if (!PHONE.matcher(phone).matches()) {
            errors.put("phone", "Please enter a valid phone number.");
        }
        if (!isStrongPassword(password)) {
            errors.put("password", "Use at least 8 characters, with at least one letter and one number.");
        }
        if (icPassportNo.isEmpty() || icPassportNo.length() > 20) {
            errors.put("icPassportNo", "Please enter your IC or passport number (up to 20 characters).");
        }
        if (emergencyName.isEmpty() || emergencyName.length() > 100) {
            errors.put("emergencyName", "Please enter the emergency contact's name.");
        }
        if (!PHONE.matcher(emergencyPhone).matches()) {
            errors.put("emergencyPhone", "Please enter a valid emergency contact phone number.");
        }

        // 2. Duplicate checks
        if (errors.isEmpty()) {
            try {
                if (customerDAO.emailExists(email)) {
                    errors.put("email", "This email is already registered.");
                }
                if (customerDAO.usernameExists(username)) {
                    errors.put("username", "This username is already taken.");
                }
            } catch (SQLException e) {
                LOG.log(Level.SEVERE, "Registration duplicate check failed", e);
                errors.put("form", "We could not reach the booking database. Please try again shortly.");
            }
        }

        // 3. Save the account (BCrypt hash, transaction in the DAO)
        if (errors.isEmpty()) {
            String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));
            try {
                customerDAO.registerCustomer(fullName, email, username, phone, hash,
                                             icPassportNo, emergencyName, emergencyPhone);
            } catch (SQLIntegrityConstraintViolationException e) {
                // A duplicate created between the check and the insert
                errors.put("form", "This email or username is already in use. Please use different details.");
            } catch (SQLException e) {
                LOG.log(Level.SEVERE, "Registration insert failed", e);
                errors.put("form", "We could not save your account. Please try again shortly.");
            }
        }

        // 4. Show the form again with the errors
        if (!errors.isEmpty()) {
            req.setAttribute("fieldErrors", errors);
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }

        // 5. Success: sign-in page with a confirmation message
        resp.sendRedirect(ctx + "/login?registered=success");
    }

    /** At least 8 characters, with at least one letter and one number. */
    private static boolean isStrongPassword(String p) {
        if (p == null || p.length() < 8) return false;
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char c : p.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c))  hasDigit = true;
        }
        return hasLetter && hasDigit;
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}