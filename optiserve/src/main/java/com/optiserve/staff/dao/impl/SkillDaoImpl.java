package com.optiserve.staff.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.staff.dao.SkillDao;
import com.optiserve.staff.entity.Skill;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** JDBC code for the skills table. */
public class SkillDaoImpl implements SkillDao {

    private static final String SELECT = "SELECT * FROM skills";

    private final JdbcHelper jdbc;

    public SkillDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Skill insert(Skill row) {
        String sql = "INSERT INTO skills (name) "
                + "VALUES (?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getName());
    }

    public Optional<Skill> findById(Long skillId) {
        return jdbc.queryOne(SELECT + " WHERE skill_id = ?", this::mapRow, skillId);
    }

    public List<Skill> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY skill_id", this::mapRow);
    }

    public boolean update(Skill row) {
        String sql = "UPDATE skills SET name = ? "
                + "WHERE skill_id = ?";
        return jdbc.update(sql, row.getName(), row.getSkillId()) > 0;
    }

    public boolean deleteById(Long skillId) {
        return jdbc.update("DELETE FROM skills WHERE skill_id = ?", skillId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM skills");
    }

    public Optional<Skill> findByName(String name) {
        return jdbc.queryOne(SELECT + " WHERE name = ?", this::mapRow, name);
    }

    /** Turns the current database row into an object. */
    private Skill mapRow(ResultSet rs) throws SQLException {
        Skill row = new Skill();
        row.setSkillId(rs.getObject("skill_id", Long.class));
        row.setName(rs.getString("name"));
        return row;
    }
}
