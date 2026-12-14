package com.optiserve.staff.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.staff.dao.EmployeeSkillDao;
import com.optiserve.staff.entity.EmployeeSkill;
import com.optiserve.staff.entity.SkillLevel;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** JDBC code for the employee_skills table. */
public class EmployeeSkillDaoImpl implements EmployeeSkillDao {

    private static final String SELECT = "SELECT * FROM employee_skills";

    private final JdbcHelper jdbc;

    public EmployeeSkillDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public EmployeeSkill insert(EmployeeSkill row) {
        String sql = "INSERT INTO employee_skills (employee_id, skill_id, skill_level) "
                + "VALUES (?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getEmployeeId(), row.getSkillId(), row.getSkillLevel());
    }

    public Optional<EmployeeSkill> findById(Long employeeId, Long skillId) {
        return jdbc.queryOne(SELECT + " WHERE employee_id = ? AND skill_id = ?", this::mapRow, employeeId, skillId);
    }

    public List<EmployeeSkill> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY employee_id, skill_id", this::mapRow);
    }

    public boolean update(EmployeeSkill row) {
        String sql = "UPDATE employee_skills SET skill_level = ? "
                + "WHERE employee_id = ? AND skill_id = ?";
        return jdbc.update(sql, row.getSkillLevel(), row.getEmployeeId(), row.getSkillId()) > 0;
    }

    public boolean deleteById(Long employeeId, Long skillId) {
        return jdbc.update("DELETE FROM employee_skills WHERE employee_id = ? AND skill_id = ?", employeeId, skillId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM employee_skills");
    }

    public List<EmployeeSkill> findByEmployee(Long employeeId) {
        return jdbc.queryList(SELECT + " WHERE employee_id = ? ORDER BY employee_id, skill_id", this::mapRow, employeeId);
    }

    public List<EmployeeSkill> findBySkill(Long skillId) {
        return jdbc.queryList(SELECT + " WHERE skill_id = ? ORDER BY employee_id, skill_id", this::mapRow, skillId);
    }

    /** Turns the current database row into an object. */
    private EmployeeSkill mapRow(ResultSet rs) throws SQLException {
        EmployeeSkill row = new EmployeeSkill();
        row.setEmployeeId(rs.getObject("employee_id", Long.class));
        row.setSkillId(rs.getObject("skill_id", Long.class));
        row.setSkillLevel(JdbcHelper.getEnum(rs, "skill_level", SkillLevel.class));
        return row;
    }
}
