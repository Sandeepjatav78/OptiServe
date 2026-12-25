package com.optiserve.staff.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.staff.dao.EmployeeSkillDao;
import com.optiserve.staff.entity.EmployeeSkill;
import com.optiserve.staff.entity.SkillLevel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the employee_skills table with plain JDBC. */
public class EmployeeSkillDaoImpl implements EmployeeSkillDao {
    private final ConnectionProvider connections;

    public EmployeeSkillDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public EmployeeSkill insert(EmployeeSkill employeeSkill) {
        String sql = "INSERT INTO employee_skills (employee_id, skill_id, skill_level) "
                + "VALUES (?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, employeeSkill.getEmployeeId());
            ps.setObject(2, employeeSkill.getSkillId());
            ps.setString(3, JdbcUtil.name(employeeSkill.getSkillLevel()));

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<EmployeeSkill> findById(Long employeeId, Long skillId) {
        String sql = "SELECT * FROM employee_skills "
                + "WHERE employee_id = ? AND skill_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, employeeId);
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

    public List<EmployeeSkill> findAll() {
        String sql = "SELECT * FROM employee_skills "
                + "ORDER BY employee_id, skill_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<EmployeeSkill> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(EmployeeSkill employeeSkill) {
        String sql = "UPDATE employee_skills "
                + "SET skill_level = ? "
                + "WHERE employee_id = ? AND skill_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, JdbcUtil.name(employeeSkill.getSkillLevel()));
            ps.setObject(2, employeeSkill.getEmployeeId());
            ps.setObject(3, employeeSkill.getSkillId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long employeeId, Long skillId) {
        String sql = "DELETE FROM employee_skills "
                + "WHERE employee_id = ? AND skill_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, employeeId);
            ps.setObject(2, skillId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM employee_skills";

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

    public List<EmployeeSkill> findByEmployee(Long employeeId) {
        String sql = "SELECT * FROM employee_skills "
                + "WHERE employee_id = ? "
                + "ORDER BY employee_id, skill_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, employeeId);

            try (ResultSet rs = ps.executeQuery()) {
                List<EmployeeSkill> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<EmployeeSkill> findBySkill(Long skillId) {
        String sql = "SELECT * FROM employee_skills "
                + "WHERE skill_id = ? "
                + "ORDER BY employee_id, skill_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, skillId);

            try (ResultSet rs = ps.executeQuery()) {
                List<EmployeeSkill> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one employee skill from the current row of the result. */
    private EmployeeSkill mapRow(ResultSet rs) throws SQLException {
        EmployeeSkill employeeSkill = new EmployeeSkill();
        employeeSkill.setEmployeeId(rs.getObject("employee_id", Long.class));
        employeeSkill.setSkillId(rs.getObject("skill_id", Long.class));
        employeeSkill.setSkillLevel(JdbcUtil.getEnum(rs, "skill_level", SkillLevel.class));
        return employeeSkill;
    }
}
