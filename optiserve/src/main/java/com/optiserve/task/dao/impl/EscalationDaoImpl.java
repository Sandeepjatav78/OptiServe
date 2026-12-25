package com.optiserve.task.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.task.dao.EscalationDao;
import com.optiserve.task.entity.Escalation;
import com.optiserve.task.entity.EscalationIssue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the escalations table with plain JDBC. */
public class EscalationDaoImpl implements EscalationDao {
    private final ConnectionProvider connections;

    public EscalationDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Escalation insert(Escalation escalation) {
        String sql = "INSERT INTO escalations (task_id, issue, reason, old_priority, new_priority, from_employee_id, to_employee_id, escalated_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, escalation.getTaskId());
            ps.setString(2, JdbcUtil.name(escalation.getIssue()));
            ps.setString(3, escalation.getReason());
            ps.setString(4, JdbcUtil.name(escalation.getOldPriority()));
            ps.setString(5, JdbcUtil.name(escalation.getNewPriority()));
            ps.setObject(6, escalation.getFromEmployeeId());
            ps.setObject(7, escalation.getToEmployeeId());
            ps.setObject(8, escalation.getEscalatedBy());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Escalation> findById(Long escalationId) {
        String sql = "SELECT * FROM escalations "
                + "WHERE escalation_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, escalationId);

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

    public List<Escalation> findAll() {
        String sql = "SELECT * FROM escalations "
                + "ORDER BY escalation_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Escalation> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Escalation escalation) {
        String sql = "UPDATE escalations "
                + "SET task_id = ?, issue = ?, reason = ?, old_priority = ?, new_priority = ?, from_employee_id = ?, to_employee_id = ?, escalated_by = ? "
                + "WHERE escalation_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, escalation.getTaskId());
            ps.setString(2, JdbcUtil.name(escalation.getIssue()));
            ps.setString(3, escalation.getReason());
            ps.setString(4, JdbcUtil.name(escalation.getOldPriority()));
            ps.setString(5, JdbcUtil.name(escalation.getNewPriority()));
            ps.setObject(6, escalation.getFromEmployeeId());
            ps.setObject(7, escalation.getToEmployeeId());
            ps.setObject(8, escalation.getEscalatedBy());
            ps.setObject(9, escalation.getEscalationId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long escalationId) {
        String sql = "DELETE FROM escalations "
                + "WHERE escalation_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, escalationId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM escalations";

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

    public List<Escalation> findByTask(Long taskId) {
        String sql = "SELECT * FROM escalations "
                + "WHERE task_id = ? "
                + "ORDER BY escalation_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, taskId);

            try (ResultSet rs = ps.executeQuery()) {
                List<Escalation> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one escalation from the current row of the result. */
    private Escalation mapRow(ResultSet rs) throws SQLException {
        Escalation escalation = new Escalation();
        escalation.setEscalationId(rs.getObject("escalation_id", Long.class));
        escalation.setTaskId(rs.getObject("task_id", Long.class));
        escalation.setIssue(JdbcUtil.getEnum(rs, "issue", EscalationIssue.class));
        escalation.setReason(rs.getString("reason"));
        escalation.setOldPriority(JdbcUtil.getEnum(rs, "old_priority", Priority.class));
        escalation.setNewPriority(JdbcUtil.getEnum(rs, "new_priority", Priority.class));
        escalation.setFromEmployeeId(rs.getObject("from_employee_id", Long.class));
        escalation.setToEmployeeId(rs.getObject("to_employee_id", Long.class));
        escalation.setEscalatedBy(rs.getObject("escalated_by", Long.class));
        escalation.setEscalatedAt(rs.getObject("escalated_at", OffsetDateTime.class));
        return escalation;
    }
}
