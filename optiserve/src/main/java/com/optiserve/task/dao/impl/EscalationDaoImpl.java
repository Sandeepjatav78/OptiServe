package com.optiserve.task.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.common.enums.Priority;
import com.optiserve.task.dao.EscalationDao;
import com.optiserve.task.entity.Escalation;
import com.optiserve.task.entity.EscalationIssue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the escalations table. */
public class EscalationDaoImpl implements EscalationDao {

    private static final String SELECT = "SELECT * FROM escalations";

    private final JdbcHelper jdbc;

    public EscalationDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Escalation insert(Escalation row) {
        String sql = "INSERT INTO escalations (task_id, issue, reason, old_priority, new_priority, from_employee_id, to_employee_id, escalated_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getTaskId(), row.getIssue(), row.getReason(), row.getOldPriority(), row.getNewPriority(), row.getFromEmployeeId(), row.getToEmployeeId(), row.getEscalatedBy());
    }

    public Optional<Escalation> findById(Long escalationId) {
        return jdbc.queryOne(SELECT + " WHERE escalation_id = ?", this::mapRow, escalationId);
    }

    public List<Escalation> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY escalation_id", this::mapRow);
    }

    public boolean update(Escalation row) {
        String sql = "UPDATE escalations SET task_id = ?, issue = ?, reason = ?, old_priority = ?, new_priority = ?, from_employee_id = ?, to_employee_id = ?, escalated_by = ? "
                + "WHERE escalation_id = ?";
        return jdbc.update(sql, row.getTaskId(), row.getIssue(), row.getReason(), row.getOldPriority(), row.getNewPriority(), row.getFromEmployeeId(), row.getToEmployeeId(), row.getEscalatedBy(), row.getEscalationId()) > 0;
    }

    public boolean deleteById(Long escalationId) {
        return jdbc.update("DELETE FROM escalations WHERE escalation_id = ?", escalationId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM escalations");
    }

    public List<Escalation> findByTask(Long taskId) {
        return jdbc.queryList(SELECT + " WHERE task_id = ? ORDER BY escalation_id", this::mapRow, taskId);
    }

    /** Turns the current database row into an object. */
    private Escalation mapRow(ResultSet rs) throws SQLException {
        Escalation row = new Escalation();
        row.setEscalationId(rs.getObject("escalation_id", Long.class));
        row.setTaskId(rs.getObject("task_id", Long.class));
        row.setIssue(JdbcHelper.getEnum(rs, "issue", EscalationIssue.class));
        row.setReason(rs.getString("reason"));
        row.setOldPriority(JdbcHelper.getEnum(rs, "old_priority", Priority.class));
        row.setNewPriority(JdbcHelper.getEnum(rs, "new_priority", Priority.class));
        row.setFromEmployeeId(rs.getObject("from_employee_id", Long.class));
        row.setToEmployeeId(rs.getObject("to_employee_id", Long.class));
        row.setEscalatedBy(rs.getObject("escalated_by", Long.class));
        row.setEscalatedAt(rs.getObject("escalated_at", OffsetDateTime.class));
        return row;
    }
}
