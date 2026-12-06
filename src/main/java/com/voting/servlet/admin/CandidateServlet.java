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

/** POST /admin/candidates  action = add | delete. Only allowed while the election is UPCOMING. */
@WebServlet("/admin/candidates")
public class CandidateServlet extends HttpServlet {

    private final ElectionDAO electionDAO = new ElectionDAO();
    private final CandidateDAO candidateDAO = new CandidateDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int electionId = WebUtil.intParam(req, "electionId");
        String action = WebUtil.param(req, "action");
        try {
            Election election = electionDAO.findById(electionId);
            if (election == null) {
                res.sendError(HttpServletResponse.SC_NOT_FOUND, "Election not found");
                return;
            }
            if (!election.isUpcoming()) {
                WebUtil.flash(req, "error", "Candidates cannot be changed after the election has started.");
            } else if ("add".equals(action)) {
                String name = WebUtil.param(req, "name");
                String party = WebUtil.param(req, "party");
                String manifesto = WebUtil.param(req, "manifesto");
                if (name.isEmpty() || name.length() > 100 || party.length() > 100 || manifesto.length() > 1000) {
                    WebUtil.flash(req, "error", "Candidate name is required (max 100 characters).");
                } else {
                    candidateDAO.add(electionId, name, party, manifesto);
                    WebUtil.flash(req, "success", "Candidate \"" + name + "\" added.");
                }
            } else if ("delete".equals(action)) {
                if (candidateDAO.delete(WebUtil.intParam(req, "candidateId"), electionId)) {
                    WebUtil.flash(req, "success", "Candidate removed.");
                } else {
                    WebUtil.flash(req, "error", "Candidate not found.");
                }
            } else {
                WebUtil.flash(req, "error", "Unknown action.");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        res.sendRedirect(req.getContextPath() + "/admin/election?id=" + electionId);
    }
}
