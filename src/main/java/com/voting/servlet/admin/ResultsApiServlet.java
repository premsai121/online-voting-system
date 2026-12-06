package com.voting.servlet.admin;

import com.voting.dao.CandidateDAO;
import com.voting.dao.ElectionDAO;
import com.voting.dao.UserDAO;
import com.voting.model.Candidate;
import com.voting.model.Election;
import com.voting.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * GET /admin/api/results?electionId=N  -> live vote tally as JSON.
 * The admin election page calls this every few seconds (real-time vote tallying).
 */
@WebServlet("/admin/api/results")
public class ResultsApiServlet extends HttpServlet {

    private final ElectionDAO electionDAO = new ElectionDAO();
    private final CandidateDAO candidateDAO = new CandidateDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int electionId = WebUtil.intParam(req, "electionId");
        try {
            Election election = electionDAO.findById(electionId);
            if (election == null) {
                res.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            List<Candidate> results = candidateDAO.findResults(electionId);
            int eligibleVoters = userDAO.countActiveVoters();

            StringBuilder json = new StringBuilder();
            json.append("{\"electionId\":").append(election.getId())
                .append(",\"status\":").append(WebUtil.json(election.getStatus()))
                .append(",\"totalVotes\":").append(election.getTotalVotes())
                .append(",\"eligibleVoters\":").append(eligibleVoters)
                .append(",\"candidates\":[");
            for (int i = 0; i < results.size(); i++) {
                Candidate c = results.get(i);
                if (i > 0) {
                    json.append(',');
                }
                json.append("{\"id\":").append(c.getId())
                    .append(",\"name\":").append(WebUtil.json(c.getName()))
                    .append(",\"party\":").append(WebUtil.json(c.getParty()))
                    .append(",\"votes\":").append(c.getVoteCount())
                    .append('}');
            }
            json.append("]}");

            res.setContentType("application/json");
            res.setCharacterEncoding("UTF-8");
            res.getWriter().write(json.toString());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
