package com.optiserve.controlroom.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.controlroom.dao.EnergyReadingDao;
import com.optiserve.controlroom.entity.EnergyReading;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the energy_readings table with plain JDBC. */
public class EnergyReadingDaoImpl implements EnergyReadingDao {
    private final ConnectionProvider connections;

    public EnergyReadingDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public EnergyReading insert(EnergyReading energyReading) {
        String sql = "INSERT INTO energy_readings (room_no, reading_date, consumption_kwh, threshold_kwh, remarks, recorded_by) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, energyReading.getRoomNo());
            ps.setObject(2, energyReading.getReadingDate());
            ps.setObject(3, energyReading.getConsumptionKwh());
            ps.setObject(4, energyReading.getThresholdKwh());
            ps.setString(5, energyReading.getRemarks());
            ps.setObject(6, energyReading.getRecordedBy());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<EnergyReading> findById(Long readingId) {
        String sql = "SELECT * FROM energy_readings "
                + "WHERE reading_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, readingId);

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

    public List<EnergyReading> findAll() {
        String sql = "SELECT * FROM energy_readings "
                + "ORDER BY reading_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<EnergyReading> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(EnergyReading energyReading) {
        String sql = "UPDATE energy_readings "
                + "SET room_no = ?, reading_date = ?, consumption_kwh = ?, threshold_kwh = ?, remarks = ?, recorded_by = ? "
                + "WHERE reading_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, energyReading.getRoomNo());
            ps.setObject(2, energyReading.getReadingDate());
            ps.setObject(3, energyReading.getConsumptionKwh());
            ps.setObject(4, energyReading.getThresholdKwh());
            ps.setString(5, energyReading.getRemarks());
            ps.setObject(6, energyReading.getRecordedBy());
            ps.setObject(7, energyReading.getReadingId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long readingId) {
        String sql = "DELETE FROM energy_readings "
                + "WHERE reading_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, readingId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM energy_readings";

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

    public List<EnergyReading> findByDate(LocalDate readingDate) {
        String sql = "SELECT * FROM energy_readings "
                + "WHERE reading_date = ? "
                + "ORDER BY reading_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, readingDate);

            try (ResultSet rs = ps.executeQuery()) {
                List<EnergyReading> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<EnergyReading> findByRoom(Integer roomNo) {
        String sql = "SELECT * FROM energy_readings "
                + "WHERE room_no = ? "
                + "ORDER BY reading_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, roomNo);

            try (ResultSet rs = ps.executeQuery()) {
                List<EnergyReading> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<EnergyReading> findOverThreshold() {
        String sql = "SELECT * FROM energy_readings "
                + "WHERE consumption_kwh > threshold_kwh "
                + "ORDER BY reading_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<EnergyReading> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one energy reading from the current row of the result. */
    private EnergyReading mapRow(ResultSet rs) throws SQLException {
        EnergyReading energyReading = new EnergyReading();
        energyReading.setReadingId(rs.getObject("reading_id", Long.class));
        energyReading.setRoomNo(rs.getObject("room_no", Integer.class));
        energyReading.setReadingDate(rs.getObject("reading_date", LocalDate.class));
        energyReading.setConsumptionKwh(rs.getBigDecimal("consumption_kwh"));
        energyReading.setThresholdKwh(rs.getBigDecimal("threshold_kwh"));
        energyReading.setRemarks(rs.getString("remarks"));
        energyReading.setRecordedBy(rs.getObject("recorded_by", Long.class));
        energyReading.setRecordedAt(rs.getObject("recorded_at", OffsetDateTime.class));
        return energyReading;
    }
}
