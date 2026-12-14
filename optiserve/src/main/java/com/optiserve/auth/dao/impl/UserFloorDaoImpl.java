package com.optiserve.auth.dao.impl;

import com.optiserve.auth.dao.UserFloorDao;
import com.optiserve.auth.entity.UserFloor;
import com.optiserve.common.db.JdbcHelper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** JDBC code for the user_floors table. */
public class UserFloorDaoImpl implements UserFloorDao {

    private static final String SELECT = "SELECT * FROM user_floors";

    private final JdbcHelper jdbc;

    public UserFloorDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public UserFloor insert(UserFloor row) {
        String sql = "INSERT INTO user_floors (user_id, floor_no) "
                + "VALUES (?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getUserId(), row.getFloorNo());
    }

    public Optional<UserFloor> findById(Long userId, Short floorNo) {
        return jdbc.queryOne(SELECT + " WHERE user_id = ? AND floor_no = ?", this::mapRow, userId, floorNo);
    }

    public List<UserFloor> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY user_id, floor_no", this::mapRow);
    }

    public boolean update(Long userId, Short oldFloorNo, Short newFloorNo) {
        String sql = "UPDATE user_floors SET floor_no = ? WHERE user_id = ? AND floor_no = ?";
        return jdbc.update(sql, newFloorNo, userId, oldFloorNo) > 0;
    }

    public boolean deleteById(Long userId, Short floorNo) {
        return jdbc.update("DELETE FROM user_floors WHERE user_id = ? AND floor_no = ?", userId, floorNo) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM user_floors");
    }

    public List<UserFloor> findByUser(Long userId) {
        return jdbc.queryList(SELECT + " WHERE user_id = ? ORDER BY user_id, floor_no", this::mapRow, userId);
    }

    public int deleteAllForUser(Long userId) {
        String sql = "DELETE FROM user_floors "
                + "WHERE user_id = ?";
        return jdbc.update(sql, userId);
    }

    /** Turns the current database row into an object. */
    private UserFloor mapRow(ResultSet rs) throws SQLException {
        UserFloor row = new UserFloor();
        row.setUserId(rs.getObject("user_id", Long.class));
        row.setFloorNo(JdbcHelper.getShort(rs, "floor_no"));
        return row;
    }
}
