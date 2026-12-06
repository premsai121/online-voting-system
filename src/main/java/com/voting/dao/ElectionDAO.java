package com.voting.dao;

import com.voting.model.Election;
import com.voting.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Data access for the elections table. */
public class ElectionDAO {

    private static final String SELECT_WITH_COUNTS =
            "SELECT e.*, "
            + " (SELECT COUNT(*) FROM candidates c WHERE c.election_id = e.id) AS candidate_count, "
            + " (SELECT COUNT(*) FROM votes v WHERE v.election_id = e.id) AS total_votes "
            + "FROM elections e ";

    public int create(String title, String description, int adminId) throws SQLException {
        String sql = "INSERT INTO elections (title, description, created_by) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setString(2, description);
            ps.setInt(3, adminId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public List<Election> findAll() throws SQLException {
        List<Election> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_WITH_COUNTS + "ORDER BY e.created_at DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Election findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_WITH_COUNTS + "WHERE e.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Elections a voter can see (ACTIVE and CLOSED), with a flag for whether they already voted. */
    public List<Election> findVisibleToVoter(int voterId) throws SQLException {
        String sql = "SELECT e.*, "
                + " (SELECT COUNT(*) FROM candidates c WHERE c.election_id = e.id) AS candidate_count, "
                + " (SELECT COUNT(*) FROM votes v WHERE v.election_id = e.id) AS total_votes, "
                + " EXISTS (SELECT 1 FROM voter_participation p "
                + "         WHERE p.election_id = e.id AND p.voter_id = ?) AS has_voted "
                + "FROM elections e WHERE e.status IN ('ACTIVE', 'CLOSED') "
                + "ORDER BY FIELD(e.status, 'ACTIVE', 'CLOSED'), e.created_at DESC";
        List<Election> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, voterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Election e = map(rs);
                    e.setVoted(rs.getBoolean("has_voted"));
                    list.add(e);
                }
            }
        }
        return list;
    }

    public boolean updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE elections SET status = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    /** Deletes an election; candidates, participation and votes are removed by ON DELETE CASCADE. */
    public boolean delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM elections WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private Election map(ResultSet rs) throws SQLException {
        Election e = new Election();
        e.setId(rs.getInt("id"));
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));
        e.setStatus(rs.getString("status"));
        e.setCreatedAt(rs.getTimestamp("created_at"));
        e.setCandidateCount(rs.getInt("candidate_count"));
        e.setTotalVotes(rs.getInt("total_votes"));
        return e;
    }
}
