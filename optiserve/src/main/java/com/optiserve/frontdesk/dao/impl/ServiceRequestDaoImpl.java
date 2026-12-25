package com.optiserve.frontdesk.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.frontdesk.dao.ServiceRequestDao;
import com.optiserve.frontdesk.entity.ServiceRequest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the service_requests table with plain JDBC. */
public class ServiceRequestDaoImpl implements ServiceRequestDao {
    private final ConnectionProvider connections;

    public ServiceRequestDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public ServiceRequest insert(ServiceRequest serviceRequest) {
        String sql = "INSERT INTO service_requests (booking_id, template_id, priority, description, task_id, created_by) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, serviceRequest.getBookingId());
            ps.setObject(2, serviceRequest.getTemplateId());
            ps.setString(3, JdbcUtil.name(serviceRequest.getPriority()));
            ps.setString(4, serviceRequest.getDescription());
            ps.setObject(5, serviceRequest.getTaskId());
            ps.setObject(6, serviceRequest.getCreatedBy());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<ServiceRequest> findById(Long requestId) {
        String sql = "SELECT * FROM service_requests "
                + "WHERE request_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, requestId);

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

    public List<ServiceRequest> findAll() {
        String sql = "SELECT * FROM service_requests "
                + "ORDER BY request_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<ServiceRequest> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(ServiceRequest serviceRequest) {
        String sql = "UPDATE service_requests "
                + "SET booking_id = ?, template_id = ?, priority = ?, description = ?, task_id = ?, created_by = ? "
                + "WHERE request_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, serviceRequest.getBookingId());
            ps.setObject(2, serviceRequest.getTemplateId());
            ps.setString(3, JdbcUtil.name(serviceRequest.getPriority()));
            ps.setString(4, serviceRequest.getDescription());
            ps.setObject(5, serviceRequest.getTaskId());
            ps.setObject(6, serviceRequest.getCreatedBy());
            ps.setObject(7, serviceRequest.getRequestId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long requestId) {
        String sql = "DELETE FROM service_requests "
                + "WHERE request_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, requestId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM service_requests";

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

    public List<ServiceRequest> findByBooking(Long bookingId) {
        String sql = "SELECT * FROM service_requests "
                + "WHERE booking_id = ? "
                + "ORDER BY request_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, bookingId);

            try (ResultSet rs = ps.executeQuery()) {
                List<ServiceRequest> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean linkTask(Long requestId, Long taskId) {
        String sql = "UPDATE service_requests "
                + "SET task_id = ? "
                + "WHERE request_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, taskId);
            ps.setObject(2, requestId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one service request from the current row of the result. */
    private ServiceRequest mapRow(ResultSet rs) throws SQLException {
        ServiceRequest serviceRequest = new ServiceRequest();
        serviceRequest.setRequestId(rs.getObject("request_id", Long.class));
        serviceRequest.setRequestCode(rs.getString("request_code"));
        serviceRequest.setBookingId(rs.getObject("booking_id", Long.class));
        serviceRequest.setTemplateId(rs.getObject("template_id", Long.class));
        serviceRequest.setPriority(JdbcUtil.getEnum(rs, "priority", Priority.class));
        serviceRequest.setDescription(rs.getString("description"));
        serviceRequest.setTaskId(rs.getObject("task_id", Long.class));
        serviceRequest.setCreatedBy(rs.getObject("created_by", Long.class));
        serviceRequest.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        return serviceRequest;
    }
}
