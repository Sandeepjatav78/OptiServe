package com.optiserve.engine.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.engine.dao.AssignmentScoreDao;
import com.optiserve.engine.entity.AssignmentScore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the assignment_scores table with plain JDBC. */
public class AssignmentScoreDaoImpl implements AssignmentScoreDao {
    private final ConnectionProvider connections;

    public AssignmentScoreDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public AssignmentScore insert(AssignmentScore assignmentScore) {
        String sql = "INSERT INTO assignment_scores (assignment_id, skill_score, floor_proximity_score, pending_workload_score, shift_buffer_score, room_priority_score) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, assignmentScore.getAssignmentId());
            ps.setObject(2, assignmentScore.getSkillScore());
            ps.setObject(3, assignmentScore.getFloorProximityScore());
            ps.setObject(4, assignmentScore.getPendingWorkloadScore());
            ps.setObject(5, assignmentScore.getShiftBufferScore());
            ps.setObject(6, assignmentScore.getRoomPriorityScore());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<AssignmentScore> findById(Long assignmentId) {
        String sql = "SELECT * FROM assignment_scores "
                + "WHERE assignment_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, assignmentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<AssignmentScore> findAll() {
        String sql = "SELECT * FROM assignment_scores "
                + "ORDER BY assignment_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<AssignmentScore> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(AssignmentScore assignmentScore) {
        String sql = "UPDATE assignment_scores "
                + "SET skill_score = ?, floor_proximity_score = ?, pending_workload_score = ?, shift_buffer_score = ?, room_priority_score = ? "
                + "WHERE assignment_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, assignmentScore.getSkillScore());
            ps.setObject(2, assignmentScore.getFloorProximityScore());
            ps.setObject(3, assignmentScore.getPendingWorkloadScore());
            ps.setObject(4, assignmentScore.getShiftBufferScore());
            ps.setObject(5, assignmentScore.getRoomPriorityScore());
            ps.setObject(6, assignmentScore.getAssignmentId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long assignmentId) {
        String sql = "DELETE FROM assignment_scores "
                + "WHERE assignment_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, assignmentId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM assignment_scores";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one assignment score from the current row of the result. */
    private AssignmentScore mapRow(ResultSet rs) throws SQLException {
        AssignmentScore assignmentScore = new AssignmentScore();
        assignmentScore.setAssignmentId(rs.getObject("assignment_id", Long.class));
        assignmentScore.setSkillScore(JdbcUtil.getShort(rs, "skill_score"));
        assignmentScore.setFloorProximityScore(JdbcUtil.getShort(rs, "floor_proximity_score"));
        assignmentScore.setPendingWorkloadScore(JdbcUtil.getShort(rs, "pending_workload_score"));
        assignmentScore.setShiftBufferScore(JdbcUtil.getShort(rs, "shift_buffer_score"));
        assignmentScore.setRoomPriorityScore(JdbcUtil.getShort(rs, "room_priority_score"));
        return assignmentScore;
    }
}
