package com.voting.servlet.voter;

import com.voting.dao.CandidateDAO;
import com.voting.dao.ElectionDAO;
import com.voting.model.Election;
import com.voting.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/** GET /voter/results?electionId=N -> final results. Only published once the election is CLOSED. */
@WebServlet("/voter/results")
public class VoterResultsServlet extends HttpServlet {

    private final ElectionDAO electionDAO = new ElectionDAO();
    private final CandidateDAO candidateDAO = new CandidateDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int electionId = WebUtil.intParam(req, "electionId");
        try {
            Election election = electionDAO.findById(electionId);
            if (election == null || !election.isClosed()) {
                WebUtil.flash(req, "error", "Results are published after the election closes.");
                res.sendRedirect(req.getContextPath() + "/voter/dashboard");
                return;
            }
            req.setAttribute("election", election);
            req.setAttribute("candidates", candidateDAO.findResults(electionId));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/voter/results.jsp").forward(req, res);
    }
}
