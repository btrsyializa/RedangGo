package com.controller;

import com.dao.InventoryDAO;
import com.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC-005: boat inventory.
 * Staff register boats and change seat quotas (FR-019 to FR-021), on /staff/boats.
 * Agents see their fleet, read-only, on /agent/boats.
 */
@WebServlet(name = "InventoryServlet", urlPatterns = {"/agent/boats", "/staff/boats"})
public class InventoryServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(InventoryServlet.class.getName());
    private static final int MAX_CAPACITY = 200;

    private final InventoryDAO inventoryDAO = new InventoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        show(req, resp, new LinkedHashMap<>());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = (User) req.getSession(false).getAttribute("loggedUser");
        if (!User.ROLE_STAFF.equals(user.getRole())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);   // agents view boats only
            return;
        }

        String ctx = req.getContextPath();
        String action = trim(req.getParameter("action"));
        Map<String, String> errors = new LinkedHashMap<>();

        try {
            Integer agentId = inventoryDAO.agentIdForStaffUser(user.getUserId());
            if (agentId == null) {
                errors.put("form", "Your account is not linked to an agent.");
            } else if ("create".equals(action)) {
                String type = trim(req.getParameter("boatType"));
                String name = trim(req.getParameter("boatName"));
                String reg  = trim(req.getParameter("registrationNo"));

                if (name.isEmpty() || name.length() > 100) {
                    errors.put("boatName", "Please enter a boat name (up to 100 characters).");
                }
                if (reg.isEmpty() || reg.length() > 60) {
                    errors.put("registrationNo", "Please enter a registration number (up to 60 characters).");
                } else if (inventoryDAO.registrationTaken(reg)) {
                    errors.put("registrationNo", "This registration number is already registered.");
                }

                if ("STANDARD".equals(type)) {
                    Integer capacity = parseWhole(req.getParameter("capacity"), 1, MAX_CAPACITY);
                    Integer quota = parseWhole(req.getParameter("quota"), 1, MAX_CAPACITY);
                    if (capacity == null) {
                        errors.put("capacity", "Seat capacity must be a whole number from 1 to " + MAX_CAPACITY + ".");
                    }
                    if (quota == null || (capacity != null && quota > capacity)) {
                        errors.put("quota", "Seats for sale must be a whole number from 1 up to the seat capacity.");
                    }
                    if (errors.isEmpty()) {
                        inventoryDAO.createStandard(agentId, name, reg, capacity, quota);
                        redirectOk(resp, ctx, "added");
                        return;
                    }
                } else if ("PRIVATE".equals(type)) {
                    Double rate = parseMoney(req.getParameter("flatRate"));
                    if (rate == null) {
                        errors.put("flatRate", "Enter a flat rate greater than zero.");
                    }
                    if (errors.isEmpty()) {
                        inventoryDAO.createPrivate(agentId, name, reg, rate);
                        redirectOk(resp, ctx, "added");
                        return;
                    }
                } else {
                    errors.put("boatType", "Choose a standard boat or a private charter.");
                }
            } else if ("quota".equals(action)) {
                int boatId = Integer.parseInt(trim(req.getParameter("boatId")));
                Integer quota = parseWhole(req.getParameter("quota"), 1, MAX_CAPACITY);
                if (quota == null) {
                    errors.put("form", "Seats for sale must be a whole number of at least 1.");
                } else if (inventoryDAO.updateQuota(boatId, agentId, quota)) {
                    redirectOk(resp, ctx, "quota");
                    return;
                } else {
                    errors.put("form", "The quota could not be saved. Check that the boat is a standard boat and the quota does not exceed its capacity.");
                }
            } else {
                errors.put("form", "Unknown action.");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Boat save failed", e);
            errors.put("form", "We could not reach the database. Please try again shortly.");
        } catch (NumberFormatException e) {
            errors.put("form", "That boat could not be found.");
        }

        show(req, resp, errors);
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, Map<String, String> errors)
            throws ServletException, IOException {
        User user = (User) req.getSession(false).getAttribute("loggedUser");
        boolean staff = User.ROLE_STAFF.equals(user.getRole());
        try {
            Integer agentId = staff
                    ? inventoryDAO.agentIdForStaffUser(user.getUserId())
                    : inventoryDAO.agentIdForAgentUser(user.getUserId());
            if (agentId == null) {
                errors.put("form", "Your account is not linked to an agent.");
                req.setAttribute("boats", java.util.Collections.emptyList());
            } else {
                req.setAttribute("boats", inventoryDAO.listForAgent(agentId));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Could not load boats", e);
            errors.put("form", "We could not load the boat list. Please try again shortly.");
            req.setAttribute("boats", java.util.Collections.emptyList());
        }
        req.setAttribute("errors", errors);
        String view = "/WEB-INF/views/InventoryJSP.jsp";
        req.getRequestDispatcher(view).forward(req, resp);
    }

    private static void redirectOk(HttpServletResponse resp, String ctx, String message) throws IOException {
        resp.sendRedirect(ctx + "/staff/boats?ok=" + message);
    }

    /** Whole number between min and max, or null if it is not one. */
    private static Integer parseWhole(String raw, int min, int max) {
        try {
            int v = Integer.parseInt(trim(raw));
            return (v >= min && v <= max) ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Positive amount in ringgit, or null. */
    private static Double parseMoney(String raw) {
        try {
            double v = Double.parseDouble(trim(raw));
            return (v > 0 && v <= 100000) ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
