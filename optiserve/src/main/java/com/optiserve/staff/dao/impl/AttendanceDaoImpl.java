package com.optiserve.staff.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.staff.dao.AttendanceDao;
import com.optiserve.staff.entity.Attendance;
import com.optiserve.staff.entity.AttendanceStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the attendance table. */
public class AttendanceDaoImpl implements AttendanceDao {

    private static final String SELECT = "SELECT * FROM attendance";

    private final JdbcHelper jdbc;

    public AttendanceDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Attendance insert(Attendance row) {
        String sql = "INSERT INTO attendance (employee_id, att_date, status, marked_by) "
                + "VALUES (?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getEmployeeId(), row.getAttDate(), row.getStatus(), row.getMarkedBy());
    }

    public Optional<Attendance> findById(Long attendanceId) {
        return jdbc.queryOne(SELECT + " WHERE attendance_id = ?", this::mapRow, attendanceId);
    }

    public List<Attendance> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY attendance_id", this::mapRow);
    }

    public boolean update(Attendance row) {
        String sql = "UPDATE attendance SET employee_id = ?, att_date = ?, status = ?, marked_by = ?, marked_at = now() "
                + "WHERE attendance_id = ?";
        return jdbc.update(sql, row.getEmployeeId(), row.getAttDate(), row.getStatus(), row.getMarkedBy(), row.getAttendanceId()) > 0;
    }

    public boolean deleteById(Long attendanceId) {
        return jdbc.update("DELETE FROM attendance WHERE attendance_id = ?", attendanceId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM attendance");
    }

    public List<Attendance> findByDate(LocalDate attDate) {
        return jdbc.queryList(SELECT + " WHERE att_date = ? ORDER BY attendance_id", this::mapRow, attDate);
    }

    public List<Attendance> findByEmployee(Long employeeId) {
        return jdbc.queryList(SELECT + " WHERE employee_id = ? ORDER BY attendance_id", this::mapRow, employeeId);
    }

    /** Turns the current database row into an object. */
    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance row = new Attendance();
        row.setAttendanceId(rs.getObject("attendance_id", Long.class));
        row.setEmployeeId(rs.getObject("employee_id", Long.class));
        row.setAttDate(rs.getObject("att_date", LocalDate.class));
        row.setStatus(JdbcHelper.getEnum(rs, "status", AttendanceStatus.class));
        row.setMarkedBy(rs.getObject("marked_by", Long.class));
        row.setMarkedAt(rs.getObject("marked_at", OffsetDateTime.class));
        return row;
    }
}
