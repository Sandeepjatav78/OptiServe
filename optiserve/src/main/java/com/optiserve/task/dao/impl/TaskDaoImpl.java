package com.optiserve.task.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.task.dao.TaskDao;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TaskSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the tasks table with plain JDBC. */
public class TaskDaoImpl implements TaskDao {
    private final ConnectionProvider connections;

    public TaskDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Task insert(Task task) {
        String sql = "INSERT INTO tasks (template_id, priority, source, source_ref, room_no, floor_no, description, assigned_employee_id, created_by, due_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, task.getTemplateId());
            ps.setString(2, JdbcUtil.name(task.getPriority()));
            ps.setString(3, JdbcUtil.name(task.getSource()));
            ps.setString(4, task.getSourceRef());
            ps.setObject(5, task.getRoomNo());
            ps.setObject(6, task.getFloorNo());
            ps.setString(7, task.getDescription());
            ps.setObject(8, task.getAssignedEmployeeId());
            ps.setObject(9, task.getCreatedBy());
            ps.setObject(10, task.getDueAt());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Task> findById(Long taskId) {
        String sql = "SELECT * FROM tasks "
                + "WHERE task_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, taskId);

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

    public List<Task> findAll() {
        String sql = "SELECT * FROM tasks "
                + "ORDER BY task_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Task> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Task task) {
        String sql = "UPDATE tasks "
                + "SET template_id = ?, priority = ?, source = ?, source_ref = ?, room_no = ?, floor_no = ?, description = ?, assigned_employee_id = ?, created_by = ?, due_at = ?, started_at = ?, completed_at = ?, completion_remarks = ? "
                + "WHERE task_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, task.getTemplateId());
            ps.setString(2, JdbcUtil.name(task.getPriority()));
            ps.setString(3, JdbcUtil.name(task.getSource()));
            ps.setString(4, task.getSourceRef());
            ps.setObject(5, task.getRoomNo());
            ps.setObject(6, task.getFloorNo());
            ps.setString(7, task.getDescription());
            ps.setObject(8, task.getAssignedEmployeeId());
            ps.setObject(9, task.getCreatedBy());
            ps.setObject(10, task.getDueAt());
            ps.setObject(11, task.getStartedAt());
            ps.setObject(12, task.getCompletedAt());
            ps.setString(13, task.getCompletionRemarks());
            ps.setObject(14, task.getTaskId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long taskId) {
        String sql = "DELETE FROM tasks "
                + "WHERE task_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, taskId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM tasks";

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

    public Optional<Task> findByTaskCode(String taskCode) {
        String sql = "SELECT * FROM tasks "
                + "WHERE task_code = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, taskCode);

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

    public List<Task> findByEmployee(Long employeeId) {
        String sql = "SELECT * FROM tasks "
                + "WHERE assigned_employee_id = ? "
                + "ORDER BY task_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, employeeId);

            try (ResultSet rs = ps.executeQuery()) {
                List<Task> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Task> findOpen() {
        String sql = "SELECT * FROM tasks "
                + "WHERE completed_at IS NULL "
                + "ORDER BY task_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Task> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Task> findOverdue() {
        String sql = "SELECT * FROM tasks "
                + "WHERE completed_at IS NULL AND due_at < now() "
                + "ORDER BY task_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Task> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean assignEmployee(Long taskId, Long employeeId) {
        String sql = "UPDATE tasks "
                + "SET assigned_employee_id = ? "
                + "WHERE task_id = ? AND completed_at IS NULL";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, employeeId);
            ps.setObject(2, taskId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean unassign(Long taskId) {
        String sql = "UPDATE tasks "
                + "SET assigned_employee_id = NULL, started_at = NULL "
                + "WHERE task_id = ? AND completed_at IS NULL";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, taskId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean markStarted(Long taskId) {
        String sql = "UPDATE tasks "
                + "SET started_at = now() "
                + "WHERE task_id = ? AND started_at IS NULL AND assigned_employee_id IS NOT NULL";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, taskId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean markCompleted(Long taskId, String remarks) {
        String sql = "UPDATE tasks "
                + "SET completed_at = now(), completion_remarks = ? "
                + "WHERE task_id = ? AND started_at IS NOT NULL AND completed_at IS NULL";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, remarks);
            ps.setObject(2, taskId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean updatePriority(Long taskId, Priority priority) {
        String sql = "UPDATE tasks "
                + "SET priority = ? "
                + "WHERE task_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, JdbcUtil.name(priority));
            ps.setObject(2, taskId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one task from the current row of the result. */
    private Task mapRow(ResultSet rs) throws SQLException {
        Task task = new Task();
        task.setTaskId(rs.getObject("task_id", Long.class));
        task.setTaskCode(rs.getString("task_code"));
        task.setTemplateId(rs.getObject("template_id", Long.class));
        task.setPriority(JdbcUtil.getEnum(rs, "priority", Priority.class));
        task.setSource(JdbcUtil.getEnum(rs, "source", TaskSource.class));
        task.setSourceRef(rs.getString("source_ref"));
        task.setRoomNo(rs.getObject("room_no", Integer.class));
        task.setFloorNo(JdbcUtil.getShort(rs, "floor_no"));
        task.setDescription(rs.getString("description"));
        task.setAssignedEmployeeId(rs.getObject("assigned_employee_id", Long.class));
        task.setCreatedBy(rs.getObject("created_by", Long.class));
        task.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        task.setDueAt(rs.getObject("due_at", OffsetDateTime.class));
        task.setStartedAt(rs.getObject("started_at", OffsetDateTime.class));
        task.setCompletedAt(rs.getObject("completed_at", OffsetDateTime.class));
        task.setCompletionRemarks(rs.getString("completion_remarks"));
        return task;
    }
}
