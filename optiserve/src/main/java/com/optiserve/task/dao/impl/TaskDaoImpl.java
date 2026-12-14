package com.optiserve.task.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.common.enums.Priority;
import com.optiserve.task.dao.TaskDao;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TaskSource;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the tasks table. */
public class TaskDaoImpl implements TaskDao {

    private static final String SELECT = "SELECT * FROM tasks";

    private final JdbcHelper jdbc;

    public TaskDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Task insert(Task row) {
        String sql = "INSERT INTO tasks (template_id, priority, source, source_ref, room_no, floor_no, description, assigned_employee_id, created_by, due_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getTemplateId(), row.getPriority(), row.getSource(), row.getSourceRef(), row.getRoomNo(), row.getFloorNo(), row.getDescription(), row.getAssignedEmployeeId(), row.getCreatedBy(), row.getDueAt());
    }

    public Optional<Task> findById(Long taskId) {
        return jdbc.queryOne(SELECT + " WHERE task_id = ?", this::mapRow, taskId);
    }

    public List<Task> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY task_id", this::mapRow);
    }

    public boolean update(Task row) {
        String sql = "UPDATE tasks SET template_id = ?, priority = ?, source = ?, source_ref = ?, room_no = ?, floor_no = ?, description = ?, assigned_employee_id = ?, created_by = ?, due_at = ?, started_at = ?, completed_at = ?, completion_remarks = ? "
                + "WHERE task_id = ?";
        return jdbc.update(sql, row.getTemplateId(), row.getPriority(), row.getSource(), row.getSourceRef(), row.getRoomNo(), row.getFloorNo(), row.getDescription(), row.getAssignedEmployeeId(), row.getCreatedBy(), row.getDueAt(), row.getStartedAt(), row.getCompletedAt(), row.getCompletionRemarks(), row.getTaskId()) > 0;
    }

    public boolean deleteById(Long taskId) {
        return jdbc.update("DELETE FROM tasks WHERE task_id = ?", taskId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM tasks");
    }

    public Optional<Task> findByTaskCode(String taskCode) {
        return jdbc.queryOne(SELECT + " WHERE task_code = ?", this::mapRow, taskCode);
    }

    public List<Task> findByEmployee(Long employeeId) {
        return jdbc.queryList(SELECT + " WHERE assigned_employee_id = ? ORDER BY task_id", this::mapRow, employeeId);
    }

    public List<Task> findOpen() {
        return jdbc.queryList(SELECT + " WHERE completed_at IS NULL ORDER BY task_id", this::mapRow);
    }

    public List<Task> findOverdue() {
        return jdbc.queryList(SELECT + " WHERE completed_at IS NULL AND due_at < now() ORDER BY task_id", this::mapRow);
    }

    public boolean assignEmployee(Long taskId, Long employeeId) {
        String sql = "UPDATE tasks SET assigned_employee_id = ? "
                + "WHERE task_id = ? AND completed_at IS NULL";
        return jdbc.update(sql, employeeId, taskId) > 0;
    }

    public boolean markStarted(Long taskId) {
        String sql = "UPDATE tasks SET started_at = now() "
                + "WHERE task_id = ? AND started_at IS NULL AND assigned_employee_id IS NOT NULL";
        return jdbc.update(sql, taskId) > 0;
    }

    public boolean markCompleted(Long taskId, String remarks) {
        String sql = "UPDATE tasks SET completed_at = now(), completion_remarks = ? "
                + "WHERE task_id = ? AND started_at IS NOT NULL AND completed_at IS NULL";
        return jdbc.update(sql, remarks, taskId) > 0;
    }

    public boolean updatePriority(Long taskId, Priority priority) {
        String sql = "UPDATE tasks SET priority = ? "
                + "WHERE task_id = ?";
        return jdbc.update(sql, priority, taskId) > 0;
    }

    /** Turns the current database row into an object. */
    private Task mapRow(ResultSet rs) throws SQLException {
        Task row = new Task();
        row.setTaskId(rs.getObject("task_id", Long.class));
        row.setTaskCode(rs.getString("task_code"));
        row.setTemplateId(rs.getObject("template_id", Long.class));
        row.setPriority(JdbcHelper.getEnum(rs, "priority", Priority.class));
        row.setSource(JdbcHelper.getEnum(rs, "source", TaskSource.class));
        row.setSourceRef(rs.getString("source_ref"));
        row.setRoomNo(rs.getObject("room_no", Integer.class));
        row.setFloorNo(JdbcHelper.getShort(rs, "floor_no"));
        row.setDescription(rs.getString("description"));
        row.setAssignedEmployeeId(rs.getObject("assigned_employee_id", Long.class));
        row.setCreatedBy(rs.getObject("created_by", Long.class));
        row.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        row.setDueAt(rs.getObject("due_at", OffsetDateTime.class));
        row.setStartedAt(rs.getObject("started_at", OffsetDateTime.class));
        row.setCompletedAt(rs.getObject("completed_at", OffsetDateTime.class));
        row.setCompletionRemarks(rs.getString("completion_remarks"));
        return row;
    }
}
