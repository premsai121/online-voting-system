package com.voting.dao;

import com.voting.model.Candidate;
import com.voting.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Data access for the candidates table. */
public class CandidateDAO {

    public void add(int electionId, String name, String party, String manifesto) throws SQLException {
        String sql = "INSERT INTO candidates (election_id, name, party, manifesto) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, electionId);
            ps.setString(2, name);
            ps.setString(3, party);
            ps.setString(4, manifesto);
            ps.executeUpdate();
        }
    }

    /** Deletes a candidate, checking that it belongs to the given election. */
    public boolean delete(int candidateId, int electionId) throws SQLException {
        String sql = "DELETE FROM candidates WHERE id = ? AND election_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            ps.setInt(2, electionId);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Candidate> findByElection(int electionId) throws SQLException {
        String sql = "SELECT * FROM candidates WHERE election_id = ? ORDER BY name";
        List<Candidate> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, electionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    /** Candidates with their vote counts, highest first (used for live tallying and results). */
    public List<Candidate> findResults(int electionId) throws SQLException {
        String sql = "SELECT c.*, COUNT(v.id) AS vote_count "
                + "FROM candidates c LEFT JOIN votes v ON v.candidate_id = c.id "
                + "WHERE c.election_id = ? "
                + "GROUP BY c.id, c.election_id, c.name, c.party, c.manifesto "
                + "ORDER BY vote_count DESC, c.name";
        List<Candidate> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, electionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Candidate c = map(rs);
                    c.setVoteCount(rs.getInt("vote_count"));
                    list.add(c);
                }
            }
        }
        return list;
    }

    private Candidate map(ResultSet rs) throws SQLException {
        Candidate c = new Candidate();
        c.setId(rs.getInt("id"));
        c.setElectionId(rs.getInt("election_id"));
        c.setName(rs.getString("name"));
        c.setParty(rs.getString("party"));
        c.setManifesto(rs.getString("manifesto"));
        return c;
    }
}
