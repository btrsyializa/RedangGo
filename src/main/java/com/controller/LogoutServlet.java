package com.controller;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Ends the session, clears the remember-me cookie, and returns to the login page
 * with a logout confirmation. The navbar uses POST. GET is also accepted.
 */
@WebServlet(name = "LogoutServlet", urlPatterns = {"/logout"})
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        performLogout(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        performLogout(req, resp);
    }

    private void performLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Stop the browser from showing a cached dashboard after logout
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        // Destroy the server-side session
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // Clear the remembered email
        Cookie remember = new Cookie(LoginServlet.REMEMBER_COOKIE, "");
        remember.setMaxAge(0);
        remember.setPath("/");
        remember.setHttpOnly(true);
        resp.addCookie(remember);

        resp.sendRedirect(req.getContextPath() + "/login.jsp?logout=success");
    }
}