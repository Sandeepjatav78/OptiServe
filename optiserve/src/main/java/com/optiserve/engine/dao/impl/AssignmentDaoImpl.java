package com.optiserve.engine.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.engine.dao.AssignmentDao;
import com.optiserve.engine.entity.Assignment;
import com.optiserve.engine.entity.AssignmentType;
import com.optiserve.engine.entity.EngineMode;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the assignments table. */
public class AssignmentDaoImpl implements AssignmentDao {

    private static final String SELECT = "SELECT * FROM assignments";

    private final JdbcHelper jdbc;

    public AssignmentDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Assignment insert(Assignment row) {
        String sql = "INSERT INTO assignments (task_id, employee_id, mode, type, override_reason, assigned_by) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getTaskId(), row.getEmployeeId(), row.getMode(), row.getType(), row.getOverrideReason(), row.getAssignedBy());
    }

    public Optional<Assignment> findById(Long assignmentId) {
        return jdbc.queryOne(SELECT + " WHERE assignment_id = ?", this::mapRow, assignmentId);
    }

    public List<Assignment> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY assignment_id", this::mapRow);
    }

    public boolean update(Assignment row) {
        String sql = "UPDATE assignments SET task_id = ?, employee_id = ?, mode = ?, type = ?, override_reason = ?, assigned_by = ? "
                + "WHERE assignment_id = ?";
        return jdbc.update(sql, row.getTaskId(), row.getEmployeeId(), row.getMode(), row.getType(), row.getOverrideReason(), row.getAssignedBy(), row.getAssignmentId()) > 0;
    }

    public boolean deleteById(Long assignmentId) {
        return jdbc.update("DELETE FROM assignments WHERE assignment_id = ?", assignmentId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM assignments");
    }

    public List<Assignment> findByTask(Long taskId) {
        return jdbc.queryList(SELECT + " WHERE task_id = ? ORDER BY assignment_id", this::mapRow, taskId);
    }

    public List<Assignment> findByEmployee(Long employeeId) {
        return jdbc.queryList(SELECT + " WHERE employee_id = ? ORDER BY assignment_id", this::mapRow, employeeId);
    }

    /** Turns the current database row into an object. */
    private Assignment mapRow(ResultSet rs) throws SQLException {
        Assignment row = new Assignment();
        row.setAssignmentId(rs.getObject("assignment_id", Long.class));
        row.setTaskId(rs.getObject("task_id", Long.class));
        row.setEmployeeId(rs.getObject("employee_id", Long.class));
        row.setMode(JdbcHelper.getEnum(rs, "mode", EngineMode.class));
        row.setType(JdbcHelper.getEnum(rs, "type", AssignmentType.class));
        row.setOverrideReason(rs.getString("override_reason"));
        row.setAssignedBy(rs.getObject("assigned_by", Long.class));
        row.setAssignedAt(rs.getObject("assigned_at", OffsetDateTime.class));
        return row;
    }
}
