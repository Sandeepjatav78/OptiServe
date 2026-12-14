package com.optiserve.task.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.common.enums.Priority;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the task_templates table. */
public class TaskTemplateDaoImpl implements TaskTemplateDao {

    private static final String SELECT = "SELECT * FROM task_templates";

    private final JdbcHelper jdbc;

    public TaskTemplateDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public TaskTemplate insert(TaskTemplate row) {
        String sql = "INSERT INTO task_templates (name, category, duration_min, default_priority, description, is_system, updated_by) "
                + "VALUES (?, ?, ?, ?, ?, COALESCE(?, FALSE), ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getName(), row.getCategory(), row.getDurationMin(), row.getDefaultPriority(), row.getDescription(), row.getIsSystem(), row.getUpdatedBy());
    }

    public Optional<TaskTemplate> findById(Long templateId) {
        return jdbc.queryOne(SELECT + " WHERE template_id = ?", this::mapRow, templateId);
    }

    public List<TaskTemplate> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY template_id", this::mapRow);
    }

    public boolean update(TaskTemplate row) {
        String sql = "UPDATE task_templates SET name = ?, category = ?, duration_min = ?, default_priority = ?, description = ?, is_system = ?, updated_by = ?, updated_at = now() "
                + "WHERE template_id = ?";
        return jdbc.update(sql, row.getName(), row.getCategory(), row.getDurationMin(), row.getDefaultPriority(), row.getDescription(), row.getIsSystem(), row.getUpdatedBy(), row.getTemplateId()) > 0;
    }

    public boolean deleteById(Long templateId) {
        return jdbc.update("DELETE FROM task_templates WHERE template_id = ?", templateId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM task_templates");
    }

    public List<TaskTemplate> findByCategory(TemplateCategory category) {
        return jdbc.queryList(SELECT + " WHERE category = ? ORDER BY template_id", this::mapRow, category);
    }

    /** Turns the current database row into an object. */
    private TaskTemplate mapRow(ResultSet rs) throws SQLException {
        TaskTemplate row = new TaskTemplate();
        row.setTemplateId(rs.getObject("template_id", Long.class));
        row.setName(rs.getString("name"));
        row.setCategory(JdbcHelper.getEnum(rs, "category", TemplateCategory.class));
        row.setDurationMin(rs.getObject("duration_min", Integer.class));
        row.setDefaultPriority(JdbcHelper.getEnum(rs, "default_priority", Priority.class));
        row.setDescription(rs.getString("description"));
        row.setIsSystem(rs.getObject("is_system", Boolean.class));
        row.setUpdatedBy(rs.getObject("updated_by", Long.class));
        row.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        return row;
    }
}
