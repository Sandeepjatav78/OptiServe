package com.optiserve.controlroom.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.enums.Priority;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.controlroom.dao.MaintenanceRequestDao;
import com.optiserve.controlroom.entity.MaintenanceRequest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the maintenance_requests table with plain JDBC. */
public class MaintenanceRequestDaoImpl implements MaintenanceRequestDao {
    private final ConnectionProvider connections;

    public MaintenanceRequestDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public MaintenanceRequest insert(MaintenanceRequest maintenanceRequest) {
        String sql = "INSERT INTO maintenance_requests (room_no, template_id, priority, description, reading_id, inspection_id, task_id, raised_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, maintenanceRequest.getRoomNo());
            ps.setObject(2, maintenanceRequest.getTemplateId());
            ps.setString(3, JdbcUtil.name(maintenanceRequest.getPriority()));
            ps.setString(4, maintenanceRequest.getDescription());
            ps.setObject(5, maintenanceRequest.getReadingId());
            ps.setObject(6, maintenanceRequest.getInspectionId());
            ps.setObject(7, maintenanceRequest.getTaskId());
            ps.setObject(8, maintenanceRequest.getRaisedBy());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<MaintenanceRequest> findById(Long requestId) {
        String sql = "SELECT * FROM maintenance_requests "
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

    public List<MaintenanceRequest> findAll() {
        String sql = "SELECT * FROM maintenance_requests "
                + "ORDER BY request_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<MaintenanceRequest> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(MaintenanceRequest maintenanceRequest) {
        String sql = "UPDATE maintenance_requests "
                + "SET room_no = ?, template_id = ?, priority = ?, description = ?, reading_id = ?, inspection_id = ?, task_id = ?, raised_by = ? "
                + "WHERE request_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, maintenanceRequest.getRoomNo());
            ps.setObject(2, maintenanceRequest.getTemplateId());
            ps.setString(3, JdbcUtil.name(maintenanceRequest.getPriority()));
            ps.setString(4, maintenanceRequest.getDescription());
            ps.setObject(5, maintenanceRequest.getReadingId());
            ps.setObject(6, maintenanceRequest.getInspectionId());
            ps.setObject(7, maintenanceRequest.getTaskId());
            ps.setObject(8, maintenanceRequest.getRaisedBy());
            ps.setObject(9, maintenanceRequest.getRequestId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long requestId) {
        String sql = "DELETE FROM maintenance_requests "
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
        String sql = "SELECT COUNT(*) FROM maintenance_requests";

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

    public List<MaintenanceRequest> findByRoom(Integer roomNo) {
        String sql = "SELECT * FROM maintenance_requests "
                + "WHERE room_no = ? "
                + "ORDER BY request_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, roomNo);

            try (ResultSet rs = ps.executeQuery()) {
                List<MaintenanceRequest> list = new ArrayList<>();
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
        String sql = "UPDATE maintenance_requests "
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

    /** Builds one maintenance request from the current row of the result. */
    private MaintenanceRequest mapRow(ResultSet rs) throws SQLException {
        MaintenanceRequest maintenanceRequest = new MaintenanceRequest();
        maintenanceRequest.setRequestId(rs.getObject("request_id", Long.class));
        maintenanceRequest.setRequestCode(rs.getString("request_code"));
        maintenanceRequest.setRoomNo(rs.getObject("room_no", Integer.class));
        maintenanceRequest.setTemplateId(rs.getObject("template_id", Long.class));
        maintenanceRequest.setPriority(JdbcUtil.getEnum(rs, "priority", Priority.class));
        maintenanceRequest.setDescription(rs.getString("description"));
        maintenanceRequest.setReadingId(rs.getObject("reading_id", Long.class));
        maintenanceRequest.setInspectionId(rs.getObject("inspection_id", Long.class));
        maintenanceRequest.setTaskId(rs.getObject("task_id", Long.class));
        maintenanceRequest.setRaisedBy(rs.getObject("raised_by", Long.class));
        maintenanceRequest.setRaisedAt(rs.getObject("raised_at", OffsetDateTime.class));
        return maintenanceRequest;
    }
}
