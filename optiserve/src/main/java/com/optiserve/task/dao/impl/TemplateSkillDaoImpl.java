package com.optiserve.task.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.task.dao.TemplateSkillDao;
import com.optiserve.task.entity.TemplateSkill;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** JDBC code for the template_skills table. */
public class TemplateSkillDaoImpl implements TemplateSkillDao {

    private static final String SELECT = "SELECT * FROM template_skills";

    private final JdbcHelper jdbc;

    public TemplateSkillDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public TemplateSkill insert(TemplateSkill row) {
        String sql = "INSERT INTO template_skills (template_id, skill_id) "
                + "VALUES (?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getTemplateId(), row.getSkillId());
    }

    public Optional<TemplateSkill> findById(Long templateId, Long skillId) {
        return jdbc.queryOne(SELECT + " WHERE template_id = ? AND skill_id = ?", this::mapRow, templateId, skillId);
    }

    public List<TemplateSkill> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY template_id, skill_id", this::mapRow);
    }

    public boolean update(Long templateId, Long oldSkillId, Long newSkillId) {
        String sql = "UPDATE template_skills SET skill_id = ? WHERE template_id = ? AND skill_id = ?";
        return jdbc.update(sql, newSkillId, templateId, oldSkillId) > 0;
    }

    public boolean deleteById(Long templateId, Long skillId) {
        return jdbc.update("DELETE FROM template_skills WHERE template_id = ? AND skill_id = ?", templateId, skillId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM template_skills");
    }

    public List<TemplateSkill> findByTemplate(Long templateId) {
        return jdbc.queryList(SELECT + " WHERE template_id = ? ORDER BY template_id, skill_id", this::mapRow, templateId);
    }

    /** Turns the current database row into an object. */
    private TemplateSkill mapRow(ResultSet rs) throws SQLException {
        TemplateSkill row = new TemplateSkill();
        row.setTemplateId(rs.getObject("template_id", Long.class));
        row.setSkillId(rs.getObject("skill_id", Long.class));
        return row;
    }
}
