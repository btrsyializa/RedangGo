package com.controller;

import com.dao.UserDAO;
import com.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * GET  /login : shows the login page, or sends a signed-in user to their dashboard.
 * POST /login : checks credentials, creates the session, and redirects by role.
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(LoginServlet.class.getName());

    public static final String REMEMBER_COOKIE = "rg_remember_username";
    private static final int SHORT_SESSION_SECONDS = 30 * 60;             // 30 minutes
    private static final int REMEMBER_SECONDS      = 14 * 24 * 60 * 60;   // 14 days
    private static final int MAX_USERNAME_LENGTH   = 50;

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        User existing = (session == null) ? null : (User) session.getAttribute("loggedUser");
        if (existing != null) {
            resp.sendRedirect(req.getContextPath() + User.homePathFor(existing.getRole()));
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String ctx = req.getContextPath();
        String username = trim(req.getParameter("username"));
        String password = req.getParameter("password");
        boolean remember = "on".equals(req.getParameter("rememberMe"));

        // 1. Basic validation
        if (username.isEmpty() || password == null || password.isEmpty()
                || username.length() > MAX_USERNAME_LENGTH) {
            resp.sendRedirect(ctx + "/login.jsp?error=empty");
            return;
        }

        // 2. Check credentials against the database
        User user;
        try {
            user = userDAO.authenticate(username.toLowerCase(Locale.ROOT), password);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Login database error", e);
            resp.sendRedirect(ctx + "/login.jsp?error=server");
            return;
        }

        // Same message for unknown username and wrong password
        if (user == null) {
            resp.sendRedirect(ctx + "/login.jsp?error=invalid");
            return;
        }

        // 3. Replace any old session to prevent session fixation
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();
        HttpSession session = req.getSession(true);

        session.setAttribute("loggedUser", user);
        session.setAttribute("userRole", user.getRole());
        session.setAttribute("subscriptionStatus", user.getSubscriptionStatus());
        session.setMaxInactiveInterval(SHORT_SESSION_SECONDS);   // always 30 minutes on the server

        // 4. Remember me stores only the username, to pre-fill the form
        Cookie usernameCookie = new Cookie(REMEMBER_COOKIE, remember ? username : "");
        usernameCookie.setMaxAge(remember ? REMEMBER_SECONDS : 0);
        usernameCookie.setPath("/");
        usernameCookie.setHttpOnly(true);
        resp.addCookie(usernameCookie);

        // 5. Redirect by role
        resp.sendRedirect(ctx + User.homePathFor(user.getRole()));
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}