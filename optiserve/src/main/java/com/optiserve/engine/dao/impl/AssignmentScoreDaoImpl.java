package com.optiserve.engine.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.engine.dao.AssignmentScoreDao;
import com.optiserve.engine.entity.AssignmentScore;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** JDBC code for the assignment_scores table. */
public class AssignmentScoreDaoImpl implements AssignmentScoreDao {

    private static final String SELECT = "SELECT * FROM assignment_scores";

    private final JdbcHelper jdbc;

    public AssignmentScoreDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public AssignmentScore insert(AssignmentScore row) {
        String sql = "INSERT INTO assignment_scores (assignment_id, skill_score, floor_proximity_score, pending_workload_score, shift_buffer_score, room_priority_score) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getAssignmentId(), row.getSkillScore(), row.getFloorProximityScore(), row.getPendingWorkloadScore(), row.getShiftBufferScore(), row.getRoomPriorityScore());
    }

    public Optional<AssignmentScore> findById(Long assignmentId) {
        return jdbc.queryOne(SELECT + " WHERE assignment_id = ?", this::mapRow, assignmentId);
    }

    public List<AssignmentScore> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY assignment_id", this::mapRow);
    }

    public boolean update(AssignmentScore row) {
        String sql = "UPDATE assignment_scores SET skill_score = ?, floor_proximity_score = ?, pending_workload_score = ?, shift_buffer_score = ?, room_priority_score = ? "
                + "WHERE assignment_id = ?";
        return jdbc.update(sql, row.getSkillScore(), row.getFloorProximityScore(), row.getPendingWorkloadScore(), row.getShiftBufferScore(), row.getRoomPriorityScore(), row.getAssignmentId()) > 0;
    }

    public boolean deleteById(Long assignmentId) {
        return jdbc.update("DELETE FROM assignment_scores WHERE assignment_id = ?", assignmentId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM assignment_scores");
    }

    /** Turns the current database row into an object. */
    private AssignmentScore mapRow(ResultSet rs) throws SQLException {
        AssignmentScore row = new AssignmentScore();
        row.setAssignmentId(rs.getObject("assignment_id", Long.class));
        row.setSkillScore(JdbcHelper.getShort(rs, "skill_score"));
        row.setFloorProximityScore(JdbcHelper.getShort(rs, "floor_proximity_score"));
        row.setPendingWorkloadScore(JdbcHelper.getShort(rs, "pending_workload_score"));
        row.setShiftBufferScore(JdbcHelper.getShort(rs, "shift_buffer_score"));
        row.setRoomPriorityScore(JdbcHelper.getShort(rs, "room_priority_score"));
        return row;
    }
}
