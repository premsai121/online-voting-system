package com.voting.dao;

import com.voting.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Casting votes. This is the most important class in the project:
 * it guarantees "one person, one vote" and keeps the ballot secret.
 */
public class VoteDAO {

    public enum VoteResult {
        SUCCESS,
        ALREADY_VOTED,
        ELECTION_NOT_ACTIVE,
        INVALID_CANDIDATE
    }

    /**
     * Casts a vote inside a single database transaction:
     *  1. check the election is ACTIVE and the candidate belongs to it (row locked with FOR UPDATE)
     *  2. insert into voter_participation - marks the voter as "voted";
     *     the UNIQUE (election_id, voter_id) key rejects a second vote,
     *     even if two requests arrive at the same moment
     *  3. insert into votes - the vote itself, with no link to the voter
     * If any step fails, everything is rolled back.
     */
    public VoteResult castVote(int voterId, int electionId, int candidateId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                String check = "SELECT e.status FROM elections e "
                        + "JOIN candidates c ON c.election_id = e.id "
                        + "WHERE e.id = ? AND c.id = ? FOR UPDATE";
                try (PreparedStatement ps = con.prepareStatement(check)) {
                    ps.setInt(1, electionId);
                    ps.setInt(2, candidateId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return VoteResult.INVALID_CANDIDATE;
                        }
                        if (!"ACTIVE".equals(rs.getString("status"))) {
                            con.rollback();
                            return VoteResult.ELECTION_NOT_ACTIVE;
                        }
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO voter_participation (election_id, voter_id) VALUES (?, ?)")) {
                    ps.setInt(1, electionId);
                    ps.setInt(2, voterId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO votes (election_id, candidate_id) VALUES (?, ?)")) {
                    ps.setInt(1, electionId);
                    ps.setInt(2, candidateId);
                    ps.executeUpdate();
                }

                con.commit();
                return VoteResult.SUCCESS;
            } catch (SQLIntegrityConstraintViolationException duplicate) {
                con.rollback();
                return VoteResult.ALREADY_VOTED;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public boolean hasVoted(int voterId, int electionId) throws SQLException {
        String sql = "SELECT 1 FROM voter_participation WHERE voter_id = ? AND election_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, voterId);
            ps.setInt(2, electionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
