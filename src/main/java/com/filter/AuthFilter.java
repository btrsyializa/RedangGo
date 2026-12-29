/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.filter;

/**
 *
 * @author batrisyia aliza
 */

import com.dao.UserDAO;
import com.model.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Protects /admin/*, /agent/*, and /customer/*:
 *  1. Adds no-cache headers to every protected response.
 *  2. Requires a logged-in session.
 *  3. Requires the user's role to match the URL area (blocks role-hopping).
 *  4. For agents, re-reads the subscription status from the database on EVERY
 *     request, so an admin's approval or an expiry takes effect immediately.
 *     If the database cannot be reached, the request is refused (fails closed).
 */
@WebFilter(urlPatterns = {"/admin/*", "/agent/*", "/customer/*", "/staff/*", "/driver/*"})
public class AuthFilter implements Filter {

    private static final Logger LOG = Logger.getLogger(AuthFilter.class.getName());

    /** Pages an agent can open while their subscription is not Active. */
    private static final Set<String> AGENT_PAGES_WHEN_RESTRICTED = Set.of(
            "/agent/dashboard.jsp",
            "/agent/subscription.jsp");

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void init(FilterConfig filterConfig) { /* no-op */ }

    @Override
    public void destroy() { /* no-op */ }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse resp = (HttpServletResponse) servletResponse;
        String ctx = req.getContextPath();

        // 1. No-cache headers on every protected response, including redirects
        applyNoCacheHeaders(resp);

        // 2. Normalise the path and reject traversal attempts
        String path = (req.getServletPath()
                + (req.getPathInfo() == null ? "" : req.getPathInfo()))
                .toLowerCase(Locale.ROOT);
        if (path.contains("..")) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // 3. Must be signed in
        HttpSession session = req.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("loggedUser");
        if (user == null) {
            resp.sendRedirect(ctx + "/login.jsp?error=session");
            return;
        }
        
        // Deactivated accounts lose access immediately, even with an open session
        try {
            if (!userDAO.isUserActive(user.getUserId())) {
                session.invalidate();
                resp.sendRedirect(ctx + "/login.jsp?error=session");
                return;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Account check failed; refusing request", e);
            resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }

        // 4. Role must match the URL area
        String requiredRole = requiredRoleFor(path);
        if (requiredRole == null || !requiredRole.equals(user.getRole())) {
            resp.sendRedirect(ctx + User.homePathFor(user.getRole()) + "?alert=forbidden");
            return;
        }

        // 5. Agent subscription gate, checked against the database on every request
        if (User.ROLE_AGENT.equals(user.getRole())) {
            String current;
            try {
                current = userDAO.findSubscriptionStatus(user.getUserId());
            } catch (SQLException e) {
                LOG.log(Level.SEVERE, "Subscription check failed; refusing request", e);
                resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                return;
            }

            // Keep the session copy in step with the database
            if (!current.equals(user.getSubscriptionStatus())) {
                user.setSubscriptionStatus(current);
                session.setAttribute("loggedUser", user);
                session.setAttribute("subscriptionStatus", current);
            }

            if (!User.SUB_ACTIVE.equals(current)
                    && !AGENT_PAGES_WHEN_RESTRICTED.contains(path)) {
                resp.sendRedirect(ctx + "/agent/dashboard.jsp?alert=restricted");
                return;
            }
        }

        // 5b. Staff work for an agent, so staff pages follow the agent's subscription (UC-005 precondition)
        if (User.ROLE_STAFF.equals(user.getRole())) {
            String agentStatus;
            try {
                agentStatus = userDAO.findAgentStatusForStaff(user.getUserId());
            } catch (SQLException e) {
                LOG.log(Level.SEVERE, "Agent subscription check failed; refusing request", e);
                resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                return;
            }
            if (!User.SUB_ACTIVE.equals(agentStatus) && !path.equals("/staff/dashboard.jsp")) {
                resp.sendRedirect(ctx + "/staff/dashboard.jsp?alert=restricted");
                return;
            }
        }

        // 6. Authorised
        chain.doFilter(req, resp);
    }

    // ----- helpers -----

    private static String requiredRoleFor(String path) {
        if (path.startsWith("/admin/"))    return User.ROLE_ADMIN;
        if (path.startsWith("/agent/"))    return User.ROLE_AGENT;
        if (path.startsWith("/customer/")) return User.ROLE_CUSTOMER;
        if (path.startsWith("/staff/"))    return User.ROLE_STAFF;
        if (path.startsWith("/driver/"))   return User.ROLE_DRIVER;
        
        return null;
    }

    /** Prevents cached copies of protected pages from being shown after logout. */
    private static void applyNoCacheHeaders(HttpServletResponse resp) {
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);
    }
}