package com.voting.servlet;

import com.voting.dao.UserDAO;
import com.voting.model.User;
import com.voting.util.PasswordUtil;
import com.voting.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/** Session-based login. After login the user is sent to the dashboard for their role. */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User user = WebUtil.currentUser(req);
        if (user != null) {
            res.sendRedirect(dashboardFor(req, user));
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = WebUtil.param(req, "email").toLowerCase();
        String password = req.getParameter("password");

        try {
            User user = userDAO.findByEmail(email);
            // Same message for "no such user" and "wrong password", so attackers can't discover emails
            if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
                req.setAttribute("error", "Invalid email or password.");
                req.setAttribute("email", email);
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, res);
                return;
            }
            if (!user.isActive()) {
                req.setAttribute("error", "Your account has been deactivated. Please contact the administrator.");
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, res);
                return;
            }

            // Prevent session fixation: throw away the old session and start a fresh one
            HttpSession old = req.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = req.getSession(true);
            user.setPasswordHash(null);
            session.setAttribute(WebUtil.SESSION_USER, user);

            WebUtil.flash(req, "success", "Welcome, " + user.getFullName() + "!");
            res.sendRedirect(dashboardFor(req, user));
        } catch (SQLException e) {
            throw new ServletException("Login failed", e);
        }
    }

    static String dashboardFor(HttpServletRequest req, User user) {
        return req.getContextPath() + (user.isAdmin() ? "/admin/dashboard" : "/voter/dashboard");
    }
}
