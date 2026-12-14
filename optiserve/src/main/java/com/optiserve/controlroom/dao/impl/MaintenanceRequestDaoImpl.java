package com.optiserve.controlroom.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.common.enums.Priority;
import com.optiserve.controlroom.dao.MaintenanceRequestDao;
import com.optiserve.controlroom.entity.MaintenanceRequest;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the maintenance_requests table. */
public class MaintenanceRequestDaoImpl implements MaintenanceRequestDao {

    private static final String SELECT = "SELECT * FROM maintenance_requests";

    private final JdbcHelper jdbc;

    public MaintenanceRequestDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public MaintenanceRequest insert(MaintenanceRequest row) {
        String sql = "INSERT INTO maintenance_requests (room_no, template_id, priority, description, reading_id, inspection_id, task_id, raised_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getRoomNo(), row.getTemplateId(), row.getPriority(), row.getDescription(), row.getReadingId(), row.getInspectionId(), row.getTaskId(), row.getRaisedBy());
    }

    public Optional<MaintenanceRequest> findById(Long requestId) {
        return jdbc.queryOne(SELECT + " WHERE request_id = ?", this::mapRow, requestId);
    }

    public List<MaintenanceRequest> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY request_id", this::mapRow);
    }

    public boolean update(MaintenanceRequest row) {
        String sql = "UPDATE maintenance_requests SET room_no = ?, template_id = ?, priority = ?, description = ?, reading_id = ?, inspection_id = ?, task_id = ?, raised_by = ? "
                + "WHERE request_id = ?";
        return jdbc.update(sql, row.getRoomNo(), row.getTemplateId(), row.getPriority(), row.getDescription(), row.getReadingId(), row.getInspectionId(), row.getTaskId(), row.getRaisedBy(), row.getRequestId()) > 0;
    }

    public boolean deleteById(Long requestId) {
        return jdbc.update("DELETE FROM maintenance_requests WHERE request_id = ?", requestId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM maintenance_requests");
    }

    public List<MaintenanceRequest> findByRoom(Integer roomNo) {
        return jdbc.queryList(SELECT + " WHERE room_no = ? ORDER BY request_id", this::mapRow, roomNo);
    }

    public boolean linkTask(Long requestId, Long taskId) {
        String sql = "UPDATE maintenance_requests SET task_id = ? "
                + "WHERE request_id = ?";
        return jdbc.update(sql, taskId, requestId) > 0;
    }

    /** Turns the current database row into an object. */
    private MaintenanceRequest mapRow(ResultSet rs) throws SQLException {
        MaintenanceRequest row = new MaintenanceRequest();
        row.setRequestId(rs.getObject("request_id", Long.class));
        row.setRequestCode(rs.getString("request_code"));
        row.setRoomNo(rs.getObject("room_no", Integer.class));
        row.setTemplateId(rs.getObject("template_id", Long.class));
        row.setPriority(JdbcHelper.getEnum(rs, "priority", Priority.class));
        row.setDescription(rs.getString("description"));
        row.setReadingId(rs.getObject("reading_id", Long.class));
        row.setInspectionId(rs.getObject("inspection_id", Long.class));
        row.setTaskId(rs.getObject("task_id", Long.class));
        row.setRaisedBy(rs.getObject("raised_by", Long.class));
        row.setRaisedAt(rs.getObject("raised_at", OffsetDateTime.class));
        return row;
    }
}
