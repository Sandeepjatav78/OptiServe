package com.optiserve.task.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.task.dao.TemplateSkillDao;
import com.optiserve.task.entity.TemplateSkill;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the template_skills table with plain JDBC. */
public class TemplateSkillDaoImpl implements TemplateSkillDao {
    private final ConnectionProvider connections;

    public TemplateSkillDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public TemplateSkill insert(TemplateSkill templateSkill) {
        String sql = "INSERT INTO template_skills (template_id, skill_id) "
                + "VALUES (?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, templateSkill.getTemplateId());
            ps.setObject(2, templateSkill.getSkillId());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<TemplateSkill> findById(Long templateId, Long skillId) {
        String sql = "SELECT * FROM template_skills "
                + "WHERE template_id = ? AND skill_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, templateId);
            ps.setObject(2, skillId);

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

    public List<TemplateSkill> findAll() {
        String sql = "SELECT * FROM template_skills "
                + "ORDER BY template_id, skill_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<TemplateSkill> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Long templateId, Long oldSkillId, Long newSkillId) {
        String sql = "UPDATE template_skills "
                + "SET skill_id = ? "
                + "WHERE template_id = ? AND skill_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, newSkillId);
            ps.setObject(2, templateId);
            ps.setObject(3, oldSkillId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long templateId, Long skillId) {
        String sql = "DELETE FROM template_skills "
                + "WHERE template_id = ? AND skill_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, templateId);
            ps.setObject(2, skillId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM template_skills";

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

    public List<TemplateSkill> findByTemplate(Long templateId) {
        String sql = "SELECT * FROM template_skills "
                + "WHERE template_id = ? "
                + "ORDER BY template_id, skill_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, templateId);

            try (ResultSet rs = ps.executeQuery()) {
                List<TemplateSkill> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one template skill from the current row of the result. */
    private TemplateSkill mapRow(ResultSet rs) throws SQLException {
        TemplateSkill templateSkill = new TemplateSkill();
        templateSkill.setTemplateId(rs.getObject("template_id", Long.class));
        templateSkill.setSkillId(rs.getObject("skill_id", Long.class));
        return templateSkill;
    }
}
