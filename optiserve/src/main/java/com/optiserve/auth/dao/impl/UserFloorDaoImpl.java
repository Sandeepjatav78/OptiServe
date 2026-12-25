package com.optiserve.auth.dao.impl;

import com.optiserve.auth.dao.UserFloorDao;
import com.optiserve.auth.entity.UserFloor;
import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the user_floors table with plain JDBC. */
public class UserFloorDaoImpl implements UserFloorDao {
    private final ConnectionProvider connections;

    public UserFloorDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public UserFloor insert(UserFloor userFloor) {
        String sql = "INSERT INTO user_floors (user_id, floor_no) "
                + "VALUES (?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, userFloor.getUserId());
            ps.setObject(2, userFloor.getFloorNo());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<UserFloor> findById(Long userId, Short floorNo) {
        String sql = "SELECT * FROM user_floors "
                + "WHERE user_id = ? AND floor_no = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, userId);
            ps.setObject(2, floorNo);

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

    public List<UserFloor> findAll() {
        String sql = "SELECT * FROM user_floors "
                + "ORDER BY user_id, floor_no";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<UserFloor> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Long userId, Short oldFloorNo, Short newFloorNo) {
        String sql = "UPDATE user_floors "
                + "SET floor_no = ? "
                + "WHERE user_id = ? AND floor_no = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, newFloorNo);
            ps.setObject(2, userId);
            ps.setObject(3, oldFloorNo);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long userId, Short floorNo) {
        String sql = "DELETE FROM user_floors "
                + "WHERE user_id = ? AND floor_no = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, userId);
            ps.setObject(2, floorNo);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM user_floors";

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

    public List<UserFloor> findByUser(Long userId) {
        String sql = "SELECT * FROM user_floors "
                + "WHERE user_id = ? "
                + "ORDER BY user_id, floor_no";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                List<UserFloor> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public int deleteAllForUser(Long userId) {
        String sql = "DELETE FROM user_floors "
                + "WHERE user_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, userId);

            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one user floor from the current row of the result. */
    private UserFloor mapRow(ResultSet rs) throws SQLException {
        UserFloor userFloor = new UserFloor();
        userFloor.setUserId(rs.getObject("user_id", Long.class));
        userFloor.setFloorNo(JdbcUtil.getShort(rs, "floor_no"));
        return userFloor;
    }
}
