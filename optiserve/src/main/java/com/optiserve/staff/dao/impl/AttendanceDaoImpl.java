package com.optiserve.staff.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.staff.dao.AttendanceDao;
import com.optiserve.staff.entity.Attendance;
import com.optiserve.staff.entity.AttendanceStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the attendance table with plain JDBC. */
public class AttendanceDaoImpl implements AttendanceDao {
    private final ConnectionProvider connections;

    public AttendanceDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Attendance insert(Attendance attendance) {
        String sql = "INSERT INTO attendance (employee_id, att_date, status, marked_by) "
                + "VALUES (?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, attendance.getEmployeeId());
            ps.setObject(2, attendance.getAttDate());
            ps.setString(3, JdbcUtil.name(attendance.getStatus()));
            ps.setObject(4, attendance.getMarkedBy());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Attendance> findById(Long attendanceId) {
        String sql = "SELECT * FROM attendance "
                + "WHERE attendance_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, attendanceId);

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

    public List<Attendance> findAll() {
        String sql = "SELECT * FROM attendance "
                + "ORDER BY attendance_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Attendance> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Attendance attendance) {
        String sql = "UPDATE attendance "
                + "SET employee_id = ?, att_date = ?, status = ?, marked_by = ?, marked_at = now() "
                + "WHERE attendance_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, attendance.getEmployeeId());
            ps.setObject(2, attendance.getAttDate());
            ps.setString(3, JdbcUtil.name(attendance.getStatus()));
            ps.setObject(4, attendance.getMarkedBy());
            ps.setObject(5, attendance.getAttendanceId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long attendanceId) {
        String sql = "DELETE FROM attendance "
                + "WHERE attendance_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, attendanceId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM attendance";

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

    public List<Attendance> findByDate(LocalDate attDate) {
        String sql = "SELECT * FROM attendance "
                + "WHERE att_date = ? "
                + "ORDER BY attendance_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, attDate);

            try (ResultSet rs = ps.executeQuery()) {
                List<Attendance> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Attendance> findByEmployee(Long employeeId) {
        String sql = "SELECT * FROM attendance "
                + "WHERE employee_id = ? "
                + "ORDER BY attendance_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, employeeId);

            try (ResultSet rs = ps.executeQuery()) {
                List<Attendance> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one attendance from the current row of the result. */
    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance attendance = new Attendance();
        attendance.setAttendanceId(rs.getObject("attendance_id", Long.class));
        attendance.setEmployeeId(rs.getObject("employee_id", Long.class));
        attendance.setAttDate(rs.getObject("att_date", LocalDate.class));
        attendance.setStatus(JdbcUtil.getEnum(rs, "status", AttendanceStatus.class));
        attendance.setMarkedBy(rs.getObject("marked_by", Long.class));
        attendance.setMarkedAt(rs.getObject("marked_at", OffsetDateTime.class));
        return attendance;
    }
}
