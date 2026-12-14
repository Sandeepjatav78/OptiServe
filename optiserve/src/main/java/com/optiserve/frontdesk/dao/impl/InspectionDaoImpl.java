package com.optiserve.frontdesk.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.frontdesk.dao.InspectionDao;
import com.optiserve.frontdesk.entity.Inspection;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the inspections table. */
public class InspectionDaoImpl implements InspectionDao {

    private static final String SELECT = "SELECT * FROM inspections";

    private final JdbcHelper jdbc;

    public InspectionDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Inspection insert(Inspection row) {
        String sql = "INSERT INTO inspections (room_no, missing_towels, missing_toiletries, damaged_bedsheet, minibar_refill, maintenance_issue, remarks, inspected_by) "
                + "VALUES (?, COALESCE(?, FALSE), COALESCE(?, FALSE), COALESCE(?, FALSE), COALESCE(?, FALSE), COALESCE(?, FALSE), ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getRoomNo(), row.getMissingTowels(), row.getMissingToiletries(), row.getDamagedBedsheet(), row.getMinibarRefill(), row.getMaintenanceIssue(), row.getRemarks(), row.getInspectedBy());
    }

    public Optional<Inspection> findById(Long inspectionId) {
        return jdbc.queryOne(SELECT + " WHERE inspection_id = ?", this::mapRow, inspectionId);
    }

    public List<Inspection> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY inspection_id", this::mapRow);
    }

    public boolean update(Inspection row) {
        String sql = "UPDATE inspections SET room_no = ?, missing_towels = ?, missing_toiletries = ?, damaged_bedsheet = ?, minibar_refill = ?, maintenance_issue = ?, remarks = ?, inspected_by = ? "
                + "WHERE inspection_id = ?";
        return jdbc.update(sql, row.getRoomNo(), row.getMissingTowels(), row.getMissingToiletries(), row.getDamagedBedsheet(), row.getMinibarRefill(), row.getMaintenanceIssue(), row.getRemarks(), row.getInspectedBy(), row.getInspectionId()) > 0;
    }

    public boolean deleteById(Long inspectionId) {
        return jdbc.update("DELETE FROM inspections WHERE inspection_id = ?", inspectionId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM inspections");
    }

    public List<Inspection> findByRoom(Integer roomNo) {
        return jdbc.queryList(SELECT + " WHERE room_no = ? ORDER BY inspection_id", this::mapRow, roomNo);
    }

    /** Turns the current database row into an object. */
    private Inspection mapRow(ResultSet rs) throws SQLException {
        Inspection row = new Inspection();
        row.setInspectionId(rs.getObject("inspection_id", Long.class));
        row.setInspectionCode(rs.getString("inspection_code"));
        row.setRoomNo(rs.getObject("room_no", Integer.class));
        row.setMissingTowels(rs.getObject("missing_towels", Boolean.class));
        row.setMissingToiletries(rs.getObject("missing_toiletries", Boolean.class));
        row.setDamagedBedsheet(rs.getObject("damaged_bedsheet", Boolean.class));
        row.setMinibarRefill(rs.getObject("minibar_refill", Boolean.class));
        row.setMaintenanceIssue(rs.getObject("maintenance_issue", Boolean.class));
        row.setRemarks(rs.getString("remarks"));
        row.setInspectedBy(rs.getObject("inspected_by", Long.class));
        row.setInspectedAt(rs.getObject("inspected_at", OffsetDateTime.class));
        return row;
    }
}
