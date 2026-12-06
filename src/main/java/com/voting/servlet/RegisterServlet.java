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

import java.io.IOException;
import java.sql.SQLException;

/** Voter self-registration. New accounts always get the VOTER role. */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String fullName = WebUtil.param(req, "fullName");
        String email = WebUtil.param(req, "email").toLowerCase();
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirmPassword");

        String error = WebUtil.validateAccount(fullName, email, password, confirm);
        try {
            if (error == null && userDAO.emailExists(email)) {
                error = "An account with this email already exists.";
            }
            if (error != null) {
                req.setAttribute("error", error);
                req.setAttribute("fullName", fullName);
                req.setAttribute("email", email);
                req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, res);
                return;
            }
            userDAO.create(fullName, email, PasswordUtil.hash(password), User.ROLE_VOTER);
        } catch (SQLException e) {
            throw new ServletException("Registration failed", e);
        }

        WebUtil.flash(req, "success", "Registration successful. Please log in.");
        res.sendRedirect(req.getContextPath() + "/login");
    }
}
