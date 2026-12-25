package com.optiserve.task.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the task_templates table with plain JDBC. */
public class TaskTemplateDaoImpl implements TaskTemplateDao {
    private final ConnectionProvider connections;

    public TaskTemplateDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public TaskTemplate insert(TaskTemplate taskTemplate) {
        String sql = "INSERT INTO task_templates (name, category, duration_min, default_priority, description, is_system, updated_by) "
                + "VALUES (?, ?, ?, ?, ?, COALESCE(?, FALSE), ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, taskTemplate.getName());
            ps.setString(2, JdbcUtil.name(taskTemplate.getCategory()));
            ps.setObject(3, taskTemplate.getDurationMin());
            ps.setString(4, JdbcUtil.name(taskTemplate.getDefaultPriority()));
            ps.setString(5, taskTemplate.getDescription());
            ps.setObject(6, taskTemplate.getIsSystem());
            ps.setObject(7, taskTemplate.getUpdatedBy());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<TaskTemplate> findById(Long templateId) {
        String sql = "SELECT * FROM task_templates "
                + "WHERE template_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, templateId);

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

    public List<TaskTemplate> findAll() {
        String sql = "SELECT * FROM task_templates "
                + "ORDER BY template_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<TaskTemplate> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(TaskTemplate taskTemplate) {
        String sql = "UPDATE task_templates "
                + "SET name = ?, category = ?, duration_min = ?, default_priority = ?, description = ?, is_system = ?, updated_by = ?, updated_at = now() "
                + "WHERE template_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, taskTemplate.getName());
            ps.setString(2, JdbcUtil.name(taskTemplate.getCategory()));
            ps.setObject(3, taskTemplate.getDurationMin());
            ps.setString(4, JdbcUtil.name(taskTemplate.getDefaultPriority()));
            ps.setString(5, taskTemplate.getDescription());
            ps.setObject(6, taskTemplate.getIsSystem());
            ps.setObject(7, taskTemplate.getUpdatedBy());
            ps.setObject(8, taskTemplate.getTemplateId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long templateId) {
        String sql = "DELETE FROM task_templates "
                + "WHERE template_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, templateId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM task_templates";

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

    public List<TaskTemplate> findByCategory(TemplateCategory category) {
        String sql = "SELECT * FROM task_templates "
                + "WHERE category = ? "
                + "ORDER BY template_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, JdbcUtil.name(category));

            try (ResultSet rs = ps.executeQuery()) {
                List<TaskTemplate> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one task template from the current row of the result. */
    private TaskTemplate mapRow(ResultSet rs) throws SQLException {
        TaskTemplate taskTemplate = new TaskTemplate();
        taskTemplate.setTemplateId(rs.getObject("template_id", Long.class));
        taskTemplate.setName(rs.getString("name"));
        taskTemplate.setCategory(JdbcUtil.getEnum(rs, "category", TemplateCategory.class));
        taskTemplate.setDurationMin(rs.getObject("duration_min", Integer.class));
        taskTemplate.setDefaultPriority(JdbcUtil.getEnum(rs, "default_priority", Priority.class));
        taskTemplate.setDescription(rs.getString("description"));
        taskTemplate.setIsSystem(rs.getObject("is_system", Boolean.class));
        taskTemplate.setUpdatedBy(rs.getObject("updated_by", Long.class));
        taskTemplate.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        return taskTemplate;
    }
}
