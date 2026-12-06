package com.voting.servlet.admin;

import com.voting.dao.ElectionDAO;
import com.voting.dao.UserDAO;
import com.voting.model.Election;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/** Admin home: all elections plus summary statistics. */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final ElectionDAO electionDAO = new ElectionDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            List<Election> elections = electionDAO.findAll();
            long active = elections.stream().filter(Election::isActive).count();
            int totalVotes = elections.stream().mapToInt(Election::getTotalVotes).sum();

            req.setAttribute("elections", elections);
            req.setAttribute("activeCount", active);
            req.setAttribute("totalVotes", totalVotes);
            req.setAttribute("voterCount", userDAO.countActiveVoters());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, res);
    }
}
