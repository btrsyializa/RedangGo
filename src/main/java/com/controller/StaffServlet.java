package com.controller;

import com.dao.StaffDAO;
import com.model.User;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC-002: the agent creates, updates and deactivates Staff and Driver accounts.
 * GET  /agent/staff  shows the list and the forms.
 * POST /agent/staff  action = create | update | status.
 * The AuthFilter has already checked that the user is an Active agent.
 */
@WebServlet(name = "StaffServlet", urlPatterns = {"/agent/staff"})
public class StaffServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(StaffServlet.class.getName());

    private static final Pattern EMAIL    = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_.]{3,50}$");
    private static final Pattern PHONE    = Pattern.compile("^[0-9+\\-\\s]{7,20}$");

    private final StaffDAO staffDAO = new StaffDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        show(req, resp, new LinkedHashMap<>());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User agent = (User) req.getSession(false).getAttribute("loggedUser");
        String ctx = req.getContextPath();
        String action = trim(req.getParameter("action"));
        Map<String, String> errors = new LinkedHashMap<>();

        try {
            switch (action) {
                case "create": {
                    String role     = trim(req.getParameter("role")).toUpperCase(Locale.ROOT);
                    String fullName = trim(req.getParameter("fullName"));
                    String email    = trim(req.getParameter("email")).toLowerCase(Locale.ROOT);
                    String username = trim(req.getParameter("username")).toLowerCase(Locale.ROOT);
                    String phone    = trim(req.getParameter("phone"));
                    String password = req.getParameter("password");

                    if (!"STAFF".equals(role) && !"DRIVER".equals(role)) {
                        errors.put("role", "Choose Staff or Driver.");
                    }
                    validateDetails(fullName, email, phone, errors);
                    if (!USERNAME.matcher(username).matches()) {
                        errors.put("username", "Use 3 to 50 letters, numbers, dots or underscores.");
                    }
                    if (!isStrongPassword(password)) {
                        errors.put("password", "Use at least 8 characters, with at least one letter and one number.");
                    }
                    if (errors.isEmpty()) {
                        if (staffDAO.emailTaken(email, 0)) {
                            errors.put("email", "This email is already in use.");
                        }
                        if (staffDAO.usernameTaken(username, 0)) {
                            errors.put("username", "This username is already taken.");
                        }
                    }
                    if (errors.isEmpty()) {
                        String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));
                        staffDAO.create(agent.getUserId(), fullName, email, username, phone, role, hash);
                        redirectOk(resp, ctx, "created");
                        return;
                    }
                    break;
                }
                case "update": {
                    int userId = parseId(req.getParameter("userId"));
                    String fullName = trim(req.getParameter("fullName"));
                    String email    = trim(req.getParameter("email")).toLowerCase(Locale.ROOT);
                    String phone    = trim(req.getParameter("phone"));
                    validateDetails(fullName, email, phone, errors);
                    if (errors.isEmpty() && staffDAO.emailTaken(email, userId)) {
                        errors.put("email", "This email is already in use.");
                    }
                    if (errors.isEmpty()) {
                        if (staffDAO.updateDetails(userId, agent.getUserId(), fullName, email, phone)) {
                            redirectOk(resp, ctx, "updated");
                            return;
                        }
                        errors.put("form", "That account could not be updated.");
                    }
                    break;
                }
                case "status": {
                    int userId = parseId(req.getParameter("userId"));
                    String status = trim(req.getParameter("status"));
                    if (!"Active".equals(status) && !"Inactive".equals(status)) {
                        errors.put("form", "Unknown status.");
                        break;
                    }
                    if (staffDAO.setStatus(userId, agent.getUserId(), status)) {
                        redirectOk(resp, ctx, "Active".equals(status) ? "reactivated" : "deactivated");
                        return;
                    }
                    errors.put("form", "That account could not be changed.");
                    break;
                }
                default:
                    errors.put("form", "Unknown action.");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Staff management failed", e);
            errors.put("form", "We could not reach the database. Please try again shortly.");
        } catch (NumberFormatException e) {
            errors.put("form", "That account could not be found.");
        }

        show(req, resp, errors);
    }

    /** Loads the agent's accounts and shows the page, with any errors. */
    private void show(HttpServletRequest req, HttpServletResponse resp, Map<String, String> errors)
            throws ServletException, IOException {
        User agent = (User) req.getSession(false).getAttribute("loggedUser");
        try {
            req.setAttribute("members", staffDAO.listForAgent(agent.getUserId()));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Could not load staff list", e);
            errors.put("form", "We could not load your staff list. Please try again shortly.");
            req.setAttribute("members", java.util.Collections.emptyList());
        }
        req.setAttribute("errors", errors);
        req.getRequestDispatcher("/WEB-INF/views/StaffJSP.jsp").forward(req, resp);
    }

    private static void validateDetails(String fullName, String email, String phone,
                                        Map<String, String> errors) {
        if (fullName.isEmpty() || fullName.length() > 100) {
            errors.put("fullName", "Please enter a name (up to 100 characters).");
        }
        if (email.isEmpty() || email.length() > 100 || !EMAIL.matcher(email).matches()) {
            errors.put("email", "Please enter a valid email address.");
        }
        if (!PHONE.matcher(phone).matches()) {
            errors.put("phone", "Please enter a valid phone number.");
        }
    }

    private static void redirectOk(HttpServletResponse resp, String ctx, String message) throws IOException {
        resp.sendRedirect(ctx + "/agent/staff?ok=" + message);
    }

    private static int parseId(String raw) {
        return Integer.parseInt(trim(raw));
    }

    private static boolean isStrongPassword(String p) {
        if (p == null || p.length() < 8) return false;
        boolean letter = false, digit = false;
        for (char c : p.toCharArray()) {
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c))  digit = true;
        }
        return letter && digit;
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
