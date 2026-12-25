package com.optiserve.staff.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.staff.dao.SkillDao;
import com.optiserve.staff.entity.Skill;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the skills table with plain JDBC. */
public class SkillDaoImpl implements SkillDao {
    private final ConnectionProvider connections;

    public SkillDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Skill insert(Skill skill) {
        String sql = "INSERT INTO skills (name) "
                + "VALUES (?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, skill.getName());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Skill> findById(Long skillId) {
        String sql = "SELECT * FROM skills "
                + "WHERE skill_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, skillId);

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

    public List<Skill> findAll() {
        String sql = "SELECT * FROM skills "
                + "ORDER BY skill_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Skill> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Skill skill) {
        String sql = "UPDATE skills "
                + "SET name = ? "
                + "WHERE skill_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, skill.getName());
            ps.setObject(2, skill.getSkillId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long skillId) {
        String sql = "DELETE FROM skills "
                + "WHERE skill_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, skillId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM skills";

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

    public Optional<Skill> findByName(String name) {
        String sql = "SELECT * FROM skills "
                + "WHERE name = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);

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

    /** Builds one skill from the current row of the result. */
    private Skill mapRow(ResultSet rs) throws SQLException {
        Skill skill = new Skill();
        skill.setSkillId(rs.getObject("skill_id", Long.class));
        skill.setName(rs.getString("name"));
        return skill;
    }
}
