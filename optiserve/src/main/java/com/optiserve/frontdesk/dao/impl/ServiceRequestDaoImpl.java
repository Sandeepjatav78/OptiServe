package com.optiserve.frontdesk.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.common.enums.Priority;
import com.optiserve.frontdesk.dao.ServiceRequestDao;
import com.optiserve.frontdesk.entity.ServiceRequest;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the service_requests table. */
public class ServiceRequestDaoImpl implements ServiceRequestDao {

    private static final String SELECT = "SELECT * FROM service_requests";

    private final JdbcHelper jdbc;

    public ServiceRequestDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public ServiceRequest insert(ServiceRequest row) {
        String sql = "INSERT INTO service_requests (booking_id, template_id, priority, description, task_id, created_by) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getBookingId(), row.getTemplateId(), row.getPriority(), row.getDescription(), row.getTaskId(), row.getCreatedBy());
    }

    public Optional<ServiceRequest> findById(Long requestId) {
        return jdbc.queryOne(SELECT + " WHERE request_id = ?", this::mapRow, requestId);
    }

    public List<ServiceRequest> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY request_id", this::mapRow);
    }

    public boolean update(ServiceRequest row) {
        String sql = "UPDATE service_requests SET booking_id = ?, template_id = ?, priority = ?, description = ?, task_id = ?, created_by = ? "
                + "WHERE request_id = ?";
        return jdbc.update(sql, row.getBookingId(), row.getTemplateId(), row.getPriority(), row.getDescription(), row.getTaskId(), row.getCreatedBy(), row.getRequestId()) > 0;
    }

    public boolean deleteById(Long requestId) {
        return jdbc.update("DELETE FROM service_requests WHERE request_id = ?", requestId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM service_requests");
    }

    public List<ServiceRequest> findByBooking(Long bookingId) {
        return jdbc.queryList(SELECT + " WHERE booking_id = ? ORDER BY request_id", this::mapRow, bookingId);
    }

    public boolean linkTask(Long requestId, Long taskId) {
        String sql = "UPDATE service_requests SET task_id = ? "
                + "WHERE request_id = ?";
        return jdbc.update(sql, taskId, requestId) > 0;
    }

    /** Turns the current database row into an object. */
    private ServiceRequest mapRow(ResultSet rs) throws SQLException {
        ServiceRequest row = new ServiceRequest();
        row.setRequestId(rs.getObject("request_id", Long.class));
        row.setRequestCode(rs.getString("request_code"));
        row.setBookingId(rs.getObject("booking_id", Long.class));
        row.setTemplateId(rs.getObject("template_id", Long.class));
        row.setPriority(JdbcHelper.getEnum(rs, "priority", Priority.class));
        row.setDescription(rs.getString("description"));
        row.setTaskId(rs.getObject("task_id", Long.class));
        row.setCreatedBy(rs.getObject("created_by", Long.class));
        row.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        return row;
    }
}
