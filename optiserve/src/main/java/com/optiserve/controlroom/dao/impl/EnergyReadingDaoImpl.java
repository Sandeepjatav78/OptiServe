package com.optiserve.controlroom.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.controlroom.dao.EnergyReadingDao;
import com.optiserve.controlroom.entity.EnergyReading;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the energy_readings table. */
public class EnergyReadingDaoImpl implements EnergyReadingDao {

    private static final String SELECT = "SELECT * FROM energy_readings";

    private final JdbcHelper jdbc;

    public EnergyReadingDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public EnergyReading insert(EnergyReading row) {
        String sql = "INSERT INTO energy_readings (room_no, reading_date, consumption_kwh, threshold_kwh, remarks, recorded_by) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getRoomNo(), row.getReadingDate(), row.getConsumptionKwh(), row.getThresholdKwh(), row.getRemarks(), row.getRecordedBy());
    }

    public Optional<EnergyReading> findById(Long readingId) {
        return jdbc.queryOne(SELECT + " WHERE reading_id = ?", this::mapRow, readingId);
    }

    public List<EnergyReading> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY reading_id", this::mapRow);
    }

    public boolean update(EnergyReading row) {
        String sql = "UPDATE energy_readings SET room_no = ?, reading_date = ?, consumption_kwh = ?, threshold_kwh = ?, remarks = ?, recorded_by = ? "
                + "WHERE reading_id = ?";
        return jdbc.update(sql, row.getRoomNo(), row.getReadingDate(), row.getConsumptionKwh(), row.getThresholdKwh(), row.getRemarks(), row.getRecordedBy(), row.getReadingId()) > 0;
    }

    public boolean deleteById(Long readingId) {
        return jdbc.update("DELETE FROM energy_readings WHERE reading_id = ?", readingId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM energy_readings");
    }

    public List<EnergyReading> findByDate(LocalDate readingDate) {
        return jdbc.queryList(SELECT + " WHERE reading_date = ? ORDER BY reading_id", this::mapRow, readingDate);
    }

    public List<EnergyReading> findByRoom(Integer roomNo) {
        return jdbc.queryList(SELECT + " WHERE room_no = ? ORDER BY reading_id", this::mapRow, roomNo);
    }

    public List<EnergyReading> findOverThreshold() {
        return jdbc.queryList(SELECT + " WHERE consumption_kwh > threshold_kwh ORDER BY reading_id", this::mapRow);
    }

    /** Turns the current database row into an object. */
    private EnergyReading mapRow(ResultSet rs) throws SQLException {
        EnergyReading row = new EnergyReading();
        row.setReadingId(rs.getObject("reading_id", Long.class));
        row.setRoomNo(rs.getObject("room_no", Integer.class));
        row.setReadingDate(rs.getObject("reading_date", LocalDate.class));
        row.setConsumptionKwh(rs.getBigDecimal("consumption_kwh"));
        row.setThresholdKwh(rs.getBigDecimal("threshold_kwh"));
        row.setRemarks(rs.getString("remarks"));
        row.setRecordedBy(rs.getObject("recorded_by", Long.class));
        row.setRecordedAt(rs.getObject("recorded_at", OffsetDateTime.class));
        return row;
    }
}
