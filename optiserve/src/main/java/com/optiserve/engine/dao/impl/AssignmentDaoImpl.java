package com.optiserve.engine.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.engine.dao.AssignmentDao;
import com.optiserve.engine.entity.Assignment;
import com.optiserve.engine.entity.AssignmentType;
import com.optiserve.engine.entity.EngineMode;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the assignments table with plain JDBC. */
public class AssignmentDaoImpl implements AssignmentDao {
    private final ConnectionProvider connections;

    public AssignmentDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Assignment insert(Assignment assignment) {
        String sql = "INSERT INTO assignments (task_id, employee_id, mode, type, override_reason, assigned_by) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, assignment.getTaskId());
            ps.setObject(2, assignment.getEmployeeId());
            ps.setString(3, JdbcUtil.name(assignment.getMode()));
            ps.setString(4, JdbcUtil.name(assignment.getType()));
            ps.setString(5, assignment.getOverrideReason());
            ps.setObject(6, assignment.getAssignedBy());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Assignment> findById(Long assignmentId) {
        String sql = "SELECT * FROM assignments "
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

    public List<Assignment> findAll() {
        String sql = "SELECT * FROM assignments "
                + "ORDER BY assignment_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Assignment> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Assignment assignment) {
        String sql = "UPDATE assignments "
                + "SET task_id = ?, employee_id = ?, mode = ?, type = ?, override_reason = ?, assigned_by = ? "
                + "WHERE assignment_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, assignment.getTaskId());
            ps.setObject(2, assignment.getEmployeeId());
            ps.setString(3, JdbcUtil.name(assignment.getMode()));
            ps.setString(4, JdbcUtil.name(assignment.getType()));
            ps.setString(5, assignment.getOverrideReason());
            ps.setObject(6, assignment.getAssignedBy());
            ps.setObject(7, assignment.getAssignmentId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long assignmentId) {
        String sql = "DELETE FROM assignments "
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
        String sql = "SELECT COUNT(*) FROM assignments";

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

    public List<Assignment> findByTask(Long taskId) {
        String sql = "SELECT * FROM assignments "
                + "WHERE task_id = ? "
                + "ORDER BY assignment_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, taskId);

            try (ResultSet rs = ps.executeQuery()) {
                List<Assignment> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Assignment> findByEmployee(Long employeeId) {
        String sql = "SELECT * FROM assignments "
                + "WHERE employee_id = ? "
                + "ORDER BY assignment_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, employeeId);

            try (ResultSet rs = ps.executeQuery()) {
                List<Assignment> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one assignment from the current row of the result. */
    private Assignment mapRow(ResultSet rs) throws SQLException {
        Assignment assignment = new Assignment();
        assignment.setAssignmentId(rs.getObject("assignment_id", Long.class));
        assignment.setTaskId(rs.getObject("task_id", Long.class));
        assignment.setEmployeeId(rs.getObject("employee_id", Long.class));
        assignment.setMode(JdbcUtil.getEnum(rs, "mode", EngineMode.class));
        assignment.setType(JdbcUtil.getEnum(rs, "type", AssignmentType.class));
        assignment.setOverrideReason(rs.getString("override_reason"));
        assignment.setAssignedBy(rs.getObject("assigned_by", Long.class));
        assignment.setAssignedAt(rs.getObject("assigned_at", OffsetDateTime.class));
        return assignment;
    }
}
