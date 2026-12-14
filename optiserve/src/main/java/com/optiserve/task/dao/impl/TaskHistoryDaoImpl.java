package com.optiserve.task.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.task.dao.TaskHistoryDao;
import com.optiserve.task.entity.TaskAction;
import com.optiserve.task.entity.TaskHistory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the task_history table. */
public class TaskHistoryDaoImpl implements TaskHistoryDao {

    private static final String SELECT = "SELECT * FROM task_history";

    private final JdbcHelper jdbc;

    public TaskHistoryDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public TaskHistory insert(TaskHistory row) {
        String sql = "INSERT INTO task_history (task_id, action, note, done_by) "
                + "VALUES (?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getTaskId(), row.getAction(), row.getNote(), row.getDoneBy());
    }

    public Optional<TaskHistory> findById(Long historyId) {
        return jdbc.queryOne(SELECT + " WHERE history_id = ?", this::mapRow, historyId);
    }

    public List<TaskHistory> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY history_id", this::mapRow);
    }

    public boolean update(TaskHistory row) {
        String sql = "UPDATE task_history SET task_id = ?, action = ?, note = ?, done_by = ? "
                + "WHERE history_id = ?";
        return jdbc.update(sql, row.getTaskId(), row.getAction(), row.getNote(), row.getDoneBy(), row.getHistoryId()) > 0;
    }

    public boolean deleteById(Long historyId) {
        return jdbc.update("DELETE FROM task_history WHERE history_id = ?", historyId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM task_history");
    }

    public List<TaskHistory> findByTask(Long taskId) {
        return jdbc.queryList(SELECT + " WHERE task_id = ? ORDER BY history_id", this::mapRow, taskId);
    }

    /** Turns the current database row into an object. */
    private TaskHistory mapRow(ResultSet rs) throws SQLException {
        TaskHistory row = new TaskHistory();
        row.setHistoryId(rs.getObject("history_id", Long.class));
        row.setTaskId(rs.getObject("task_id", Long.class));
        row.setAction(JdbcHelper.getEnum(rs, "action", TaskAction.class));
        row.setNote(rs.getString("note"));
        row.setDoneBy(rs.getObject("done_by", Long.class));
        row.setDoneAt(rs.getObject("done_at", OffsetDateTime.class));
        return row;
    }
}
