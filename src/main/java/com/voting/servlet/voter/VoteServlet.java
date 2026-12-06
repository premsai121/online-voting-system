package com.voting.servlet.voter;

import com.voting.dao.CandidateDAO;
import com.voting.dao.ElectionDAO;
import com.voting.dao.VoteDAO;
import com.voting.dao.VoteDAO.VoteResult;
import com.voting.model.Election;
import com.voting.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * GET  /voter/vote?electionId=N -> the ballot
 * POST /voter/vote              -> cast the vote (once per election)
 */
@WebServlet("/voter/vote")
public class VoteServlet extends HttpServlet {

    private final ElectionDAO electionDAO = new ElectionDAO();
    private final CandidateDAO candidateDAO = new CandidateDAO();
    private final VoteDAO voteDAO = new VoteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int electionId = WebUtil.intParam(req, "electionId");
        int voterId = WebUtil.currentUser(req).getId();
        String dashboard = req.getContextPath() + "/voter/dashboard";
        try {
            Election election = electionDAO.findById(electionId);
            if (election == null || !election.isActive()) {
                WebUtil.flash(req, "error", "This election is not open for voting.");
                res.sendRedirect(dashboard);
                return;
            }
            if (voteDAO.hasVoted(voterId, electionId)) {
                WebUtil.flash(req, "info", "You have already voted in \"" + election.getTitle() + "\".");
                res.sendRedirect(dashboard);
                return;
            }
            req.setAttribute("election", election);
            req.setAttribute("candidates", candidateDAO.findByElection(electionId));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/voter/vote.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int electionId = WebUtil.intParam(req, "electionId");
        int candidateId = WebUtil.intParam(req, "candidateId");
        int voterId = WebUtil.currentUser(req).getId();

        if (candidateId < 0) {
            WebUtil.flash(req, "error", "Please select a candidate.");
            res.sendRedirect(req.getContextPath() + "/voter/vote?electionId=" + electionId);
            return;
        }

        try {
            VoteResult result = voteDAO.castVote(voterId, electionId, candidateId);
            switch (result) {
                case SUCCESS -> WebUtil.flash(req, "success", "Your vote has been recorded. Thank you for voting!");
                case ALREADY_VOTED -> WebUtil.flash(req, "error", "You have already voted in this election.");
                case ELECTION_NOT_ACTIVE -> WebUtil.flash(req, "error", "This election is no longer open for voting.");
                case INVALID_CANDIDATE -> WebUtil.flash(req, "error", "Invalid candidate selected.");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        res.sendRedirect(req.getContextPath() + "/voter/dashboard");
    }
}
