package com.optiserve.staff.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.staff.dao.ShiftDao;
import com.optiserve.staff.entity.Shift;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the shifts table. */
public class ShiftDaoImpl implements ShiftDao {

    private static final String SELECT = "SELECT * FROM shifts";

    private final JdbcHelper jdbc;

    public ShiftDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Shift insert(Shift row) {
        String sql = "INSERT INTO shifts (name, start_time, end_time) "
                + "VALUES (?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getName(), row.getStartTime(), row.getEndTime());
    }

    public Optional<Shift> findById(Long shiftId) {
        return jdbc.queryOne(SELECT + " WHERE shift_id = ?", this::mapRow, shiftId);
    }

    public List<Shift> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY shift_id", this::mapRow);
    }

    public boolean update(Shift row) {
        String sql = "UPDATE shifts SET name = ?, start_time = ?, end_time = ? "
                + "WHERE shift_id = ?";
        return jdbc.update(sql, row.getName(), row.getStartTime(), row.getEndTime(), row.getShiftId()) > 0;
    }

    public boolean deleteById(Long shiftId) {
        return jdbc.update("DELETE FROM shifts WHERE shift_id = ?", shiftId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM shifts");
    }

    public Optional<Shift> findByName(String name) {
        return jdbc.queryOne(SELECT + " WHERE name = ?", this::mapRow, name);
    }

    /** Turns the current database row into an object. */
    private Shift mapRow(ResultSet rs) throws SQLException {
        Shift row = new Shift();
        row.setShiftId(rs.getObject("shift_id", Long.class));
        row.setName(rs.getString("name"));
        row.setStartTime(rs.getObject("start_time", LocalTime.class));
        row.setEndTime(rs.getObject("end_time", LocalTime.class));
        return row;
    }
}
