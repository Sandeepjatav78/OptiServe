package com.optiserve.task.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.task.dao.TaskHistoryDao;
import com.optiserve.task.entity.TaskAction;
import com.optiserve.task.entity.TaskHistory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the task_history table with plain JDBC. */
public class TaskHistoryDaoImpl implements TaskHistoryDao {
    private final ConnectionProvider connections;

    public TaskHistoryDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public TaskHistory insert(TaskHistory taskHistory) {
        String sql = "INSERT INTO task_history (task_id, action, note, done_by) "
                + "VALUES (?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, taskHistory.getTaskId());
            ps.setString(2, JdbcUtil.name(taskHistory.getAction()));
            ps.setString(3, taskHistory.getNote());
            ps.setObject(4, taskHistory.getDoneBy());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<TaskHistory> findById(Long historyId) {
        String sql = "SELECT * FROM task_history "
                + "WHERE history_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, historyId);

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

    public List<TaskHistory> findAll() {
        String sql = "SELECT * FROM task_history "
                + "ORDER BY history_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<TaskHistory> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(TaskHistory taskHistory) {
        String sql = "UPDATE task_history "
                + "SET task_id = ?, action = ?, note = ?, done_by = ? "
                + "WHERE history_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, taskHistory.getTaskId());
            ps.setString(2, JdbcUtil.name(taskHistory.getAction()));
            ps.setString(3, taskHistory.getNote());
            ps.setObject(4, taskHistory.getDoneBy());
            ps.setObject(5, taskHistory.getHistoryId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long historyId) {
        String sql = "DELETE FROM task_history "
                + "WHERE history_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, historyId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM task_history";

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

    public List<TaskHistory> findByTask(Long taskId) {
        String sql = "SELECT * FROM task_history "
                + "WHERE task_id = ? "
                + "ORDER BY history_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, taskId);

            try (ResultSet rs = ps.executeQuery()) {
                List<TaskHistory> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one task history from the current row of the result. */
    private TaskHistory mapRow(ResultSet rs) throws SQLException {
        TaskHistory taskHistory = new TaskHistory();
        taskHistory.setHistoryId(rs.getObject("history_id", Long.class));
        taskHistory.setTaskId(rs.getObject("task_id", Long.class));
        taskHistory.setAction(JdbcUtil.getEnum(rs, "action", TaskAction.class));
        taskHistory.setNote(rs.getString("note"));
        taskHistory.setDoneBy(rs.getObject("done_by", Long.class));
        taskHistory.setDoneAt(rs.getObject("done_at", OffsetDateTime.class));
        return taskHistory;
    }
}
