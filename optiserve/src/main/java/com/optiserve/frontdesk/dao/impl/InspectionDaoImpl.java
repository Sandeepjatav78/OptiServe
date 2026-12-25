package com.optiserve.frontdesk.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.frontdesk.dao.InspectionDao;
import com.optiserve.frontdesk.entity.Inspection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the inspections table with plain JDBC. */
public class InspectionDaoImpl implements InspectionDao {
    private final ConnectionProvider connections;

    public InspectionDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Inspection insert(Inspection inspection) {
        String sql = "INSERT INTO inspections (room_no, missing_towels, missing_toiletries, damaged_bedsheet, minibar_refill, maintenance_issue, remarks, inspected_by) "
                + "VALUES (?, COALESCE(?, FALSE), COALESCE(?, FALSE), COALESCE(?, FALSE), COALESCE(?, FALSE), COALESCE(?, FALSE), ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, inspection.getRoomNo());
            ps.setObject(2, inspection.getMissingTowels());
            ps.setObject(3, inspection.getMissingToiletries());
            ps.setObject(4, inspection.getDamagedBedsheet());
            ps.setObject(5, inspection.getMinibarRefill());
            ps.setObject(6, inspection.getMaintenanceIssue());
            ps.setString(7, inspection.getRemarks());
            ps.setObject(8, inspection.getInspectedBy());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Inspection> findById(Long inspectionId) {
        String sql = "SELECT * FROM inspections "
                + "WHERE inspection_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, inspectionId);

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

    public List<Inspection> findAll() {
        String sql = "SELECT * FROM inspections "
                + "ORDER BY inspection_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Inspection> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Inspection inspection) {
        String sql = "UPDATE inspections "
                + "SET room_no = ?, missing_towels = ?, missing_toiletries = ?, damaged_bedsheet = ?, minibar_refill = ?, maintenance_issue = ?, remarks = ?, inspected_by = ? "
                + "WHERE inspection_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, inspection.getRoomNo());
            ps.setObject(2, inspection.getMissingTowels());
            ps.setObject(3, inspection.getMissingToiletries());
            ps.setObject(4, inspection.getDamagedBedsheet());
            ps.setObject(5, inspection.getMinibarRefill());
            ps.setObject(6, inspection.getMaintenanceIssue());
            ps.setString(7, inspection.getRemarks());
            ps.setObject(8, inspection.getInspectedBy());
            ps.setObject(9, inspection.getInspectionId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long inspectionId) {
        String sql = "DELETE FROM inspections "
                + "WHERE inspection_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, inspectionId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM inspections";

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

    public List<Inspection> findByRoom(Integer roomNo) {
        String sql = "SELECT * FROM inspections "
                + "WHERE room_no = ? "
                + "ORDER BY inspection_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, roomNo);

            try (ResultSet rs = ps.executeQuery()) {
                List<Inspection> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one inspection from the current row of the result. */
    private Inspection mapRow(ResultSet rs) throws SQLException {
        Inspection inspection = new Inspection();
        inspection.setInspectionId(rs.getObject("inspection_id", Long.class));
        inspection.setInspectionCode(rs.getString("inspection_code"));
        inspection.setRoomNo(rs.getObject("room_no", Integer.class));
        inspection.setMissingTowels(rs.getObject("missing_towels", Boolean.class));
        inspection.setMissingToiletries(rs.getObject("missing_toiletries", Boolean.class));
        inspection.setDamagedBedsheet(rs.getObject("damaged_bedsheet", Boolean.class));
        inspection.setMinibarRefill(rs.getObject("minibar_refill", Boolean.class));
        inspection.setMaintenanceIssue(rs.getObject("maintenance_issue", Boolean.class));
        inspection.setRemarks(rs.getString("remarks"));
        inspection.setInspectedBy(rs.getObject("inspected_by", Long.class));
        inspection.setInspectedAt(rs.getObject("inspected_at", OffsetDateTime.class));
        return inspection;
    }
}
