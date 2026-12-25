package com.optiserve.staff.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.staff.dao.ShiftDao;
import com.optiserve.staff.entity.Shift;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the shifts table with plain JDBC. */
public class ShiftDaoImpl implements ShiftDao {
    private final ConnectionProvider connections;

    public ShiftDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Shift insert(Shift shift) {
        String sql = "INSERT INTO shifts (name, start_time, end_time) "
                + "VALUES (?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, shift.getName());
            ps.setObject(2, shift.getStartTime());
            ps.setObject(3, shift.getEndTime());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Shift> findById(Long shiftId) {
        String sql = "SELECT * FROM shifts "
                + "WHERE shift_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, shiftId);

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

    public List<Shift> findAll() {
        String sql = "SELECT * FROM shifts "
                + "ORDER BY shift_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Shift> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Shift shift) {
        String sql = "UPDATE shifts "
                + "SET name = ?, start_time = ?, end_time = ? "
                + "WHERE shift_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, shift.getName());
            ps.setObject(2, shift.getStartTime());
            ps.setObject(3, shift.getEndTime());
            ps.setObject(4, shift.getShiftId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long shiftId) {
        String sql = "DELETE FROM shifts "
                + "WHERE shift_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, shiftId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM shifts";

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

    public Optional<Shift> findByName(String name) {
        String sql = "SELECT * FROM shifts "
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

    /** Builds one shift from the current row of the result. */
    private Shift mapRow(ResultSet rs) throws SQLException {
        Shift shift = new Shift();
        shift.setShiftId(rs.getObject("shift_id", Long.class));
        shift.setName(rs.getString("name"));
        shift.setStartTime(rs.getObject("start_time", LocalTime.class));
        shift.setEndTime(rs.getObject("end_time", LocalTime.class));
        return shift;
    }
}
