package com.voting.servlet.admin;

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

/**
 * GET  /admin/voters -> list of registered voters
 * POST /admin/voters -> action = add | activate | deactivate
 */
@WebServlet("/admin/voters")
public class VoterManagementServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            req.setAttribute("voters", userDAO.findAllVoters());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/voters.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = WebUtil.param(req, "action");
        try {
            switch (action) {
                case "add" -> addVoter(req);
                case "activate", "deactivate" -> {
                    boolean activate = "activate".equals(action);
                    if (userDAO.setVoterActive(WebUtil.intParam(req, "userId"), activate)) {
                        WebUtil.flash(req, "success", activate ? "Voter activated." : "Voter deactivated.");
                    } else {
                        WebUtil.flash(req, "error", "Voter not found.");
                    }
                }
                default -> WebUtil.flash(req, "error", "Unknown action.");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        res.sendRedirect(req.getContextPath() + "/admin/voters");
    }

    private void addVoter(HttpServletRequest req) throws SQLException {
        String fullName = WebUtil.param(req, "fullName");
        String email = WebUtil.param(req, "email").toLowerCase();
        String password = req.getParameter("password");

        String error = WebUtil.validateAccount(fullName, email, password, password);
        if (error == null && userDAO.emailExists(email)) {
            error = "An account with this email already exists.";
        }
        if (error != null) {
            WebUtil.flash(req, "error", error);
            return;
        }
        userDAO.create(fullName, email, PasswordUtil.hash(password), User.ROLE_VOTER);
        WebUtil.flash(req, "success", "Voter " + fullName + " added.");
    }
}
