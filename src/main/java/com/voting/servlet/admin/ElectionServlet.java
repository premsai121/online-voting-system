package com.voting.servlet.admin;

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

/**
 * GET  /admin/election?id=N  -> manage one election (candidates, status, live results)
 * POST /admin/election       -> action = create | start | close | delete
 *
 * Lifecycle: UPCOMING -> ACTIVE -> CLOSED. Candidates can only change while UPCOMING.
 */
@WebServlet("/admin/election")
public class ElectionServlet extends HttpServlet {

    private static final int MIN_CANDIDATES = 2;

    private final ElectionDAO electionDAO = new ElectionDAO();
    private final CandidateDAO candidateDAO = new CandidateDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int id = WebUtil.intParam(req, "id");
        try {
            Election election = electionDAO.findById(id);
            if (election == null) {
                res.sendError(HttpServletResponse.SC_NOT_FOUND, "Election not found");
                return;
            }
            req.setAttribute("election", election);
            req.setAttribute("candidates", candidateDAO.findResults(id));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/election.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = WebUtil.param(req, "action");
        String ctx = req.getContextPath();
        try {
            if ("create".equals(action)) {
                create(req, res);
                return;
            }

            int id = WebUtil.intParam(req, "id");
            Election election = electionDAO.findById(id);
            if (election == null) {
                res.sendError(HttpServletResponse.SC_NOT_FOUND, "Election not found");
                return;
            }

            switch (action) {
                case "start" -> {
                    if (!election.isUpcoming()) {
                        WebUtil.flash(req, "error", "Only upcoming elections can be started.");
                    } else if (election.getCandidateCount() < MIN_CANDIDATES) {
                        WebUtil.flash(req, "error", "Add at least " + MIN_CANDIDATES + " candidates before starting.");
                    } else {
                        electionDAO.updateStatus(id, Election.ACTIVE);
                        WebUtil.flash(req, "success", "Election started. Voters can now vote.");
                    }
                }
                case "close" -> {
                    if (!election.isActive()) {
                        WebUtil.flash(req, "error", "Only active elections can be closed.");
                    } else {
                        electionDAO.updateStatus(id, Election.CLOSED);
                        WebUtil.flash(req, "success", "Election closed. Results are now published to voters.");
                    }
                }
                case "delete" -> {
                    if (election.isActive()) {
                        WebUtil.flash(req, "error", "Close the election before deleting it.");
                    } else {
                        electionDAO.delete(id);
                        WebUtil.flash(req, "success", "Election deleted.");
                        res.sendRedirect(ctx + "/admin/dashboard");
                        return;
                    }
                }
                default -> WebUtil.flash(req, "error", "Unknown action.");
            }
            res.sendRedirect(ctx + "/admin/election?id=" + id);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void create(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        String title = WebUtil.param(req, "title");
        String description = WebUtil.param(req, "description");
        if (title.isEmpty() || title.length() > 150) {
            WebUtil.flash(req, "error", "Election title is required (max 150 characters).");
            res.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }
        if (description.length() > 1000) {
            description = description.substring(0, 1000);
        }
        int id = electionDAO.create(title, description, WebUtil.currentUser(req).getId());
        WebUtil.flash(req, "success", "Election created. Now add the candidates.");
        res.sendRedirect(req.getContextPath() + "/admin/election?id=" + id);
    }
}
