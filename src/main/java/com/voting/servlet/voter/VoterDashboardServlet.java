package com.voting.servlet.voter;

import com.voting.dao.ElectionDAO;
import com.voting.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/** Voter home: active elections to vote in, and closed elections with results. */
@WebServlet("/voter/dashboard")
public class VoterDashboardServlet extends HttpServlet {

    private final ElectionDAO electionDAO = new ElectionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            int voterId = WebUtil.currentUser(req).getId();
            req.setAttribute("elections", electionDAO.findVisibleToVoter(voterId));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/voter/dashboard.jsp").forward(req, res);
    }
}
