package com.optiserve.auth.dao.impl;

import com.optiserve.auth.dao.UserDao;
import com.optiserve.auth.entity.Role;
import com.optiserve.auth.entity.User;
import com.optiserve.common.db.JdbcHelper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the users table. */
public class UserDaoImpl implements UserDao {

    private static final String SELECT = "SELECT * FROM users";

    private final JdbcHelper jdbc;

    public UserDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public User insert(User row) {
        String sql = "INSERT INTO users (username, full_name, email, phone, password_hash, role, is_active) "
                + "VALUES (?, ?, ?, ?, ?, ?, COALESCE(?, TRUE)) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getUsername(), row.getFullName(), row.getEmail(), row.getPhone(), row.getPasswordHash(), row.getRole(), row.getIsActive());
    }

    public Optional<User> findById(Long userId) {
        return jdbc.queryOne(SELECT + " WHERE user_id = ?", this::mapRow, userId);
    }

    public List<User> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY user_id", this::mapRow);
    }

    public boolean update(User row) {
        String sql = "UPDATE users SET username = ?, full_name = ?, email = ?, phone = ?, password_hash = ?, role = ?, is_active = ?, updated_at = now() "
                + "WHERE user_id = ?";
        return jdbc.update(sql, row.getUsername(), row.getFullName(), row.getEmail(), row.getPhone(), row.getPasswordHash(), row.getRole(), row.getIsActive(), row.getUserId()) > 0;
    }

    public boolean deleteById(Long userId) {
        return jdbc.update("DELETE FROM users WHERE user_id = ?", userId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM users");
    }

    public Optional<User> findByUsername(String username) {
        return jdbc.queryOne(SELECT + " WHERE username = ?", this::mapRow, username);
    }

    public List<User> findByRole(Role role) {
        return jdbc.queryList(SELECT + " WHERE role = ? ORDER BY user_id", this::mapRow, role);
    }

    public boolean setActive(Long userId, Boolean active) {
        String sql = "UPDATE users SET is_active = ?, updated_at = now() "
                + "WHERE user_id = ?";
        return jdbc.update(sql, active, userId) > 0;
    }

    /** Turns the current database row into an object. */
    private User mapRow(ResultSet rs) throws SQLException {
        User row = new User();
        row.setUserId(rs.getObject("user_id", Long.class));
        row.setUsername(rs.getString("username"));
        row.setFullName(rs.getString("full_name"));
        row.setEmail(rs.getString("email"));
        row.setPhone(rs.getString("phone"));
        row.setPasswordHash(rs.getString("password_hash"));
        row.setRole(JdbcHelper.getEnum(rs, "role", Role.class));
        row.setIsActive(rs.getObject("is_active", Boolean.class));
        row.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        row.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        return row;
    }
}
