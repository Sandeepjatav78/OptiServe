package com.optiserve.inventory.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.inventory.dao.InternalRequestDao;
import com.optiserve.inventory.entity.Decision;
import com.optiserve.inventory.entity.InternalRequest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the internal_requests table with plain JDBC. */
public class InternalRequestDaoImpl implements InternalRequestDao {
    private final ConnectionProvider connections;

    public InternalRequestDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public InternalRequest insert(InternalRequest internalRequest) {
        String sql = "INSERT INTO internal_requests (item_id, qty_requested, floor_no, reason, inspection_id, requested_by) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, internalRequest.getItemId());
            ps.setObject(2, internalRequest.getQtyRequested());
            ps.setObject(3, internalRequest.getFloorNo());
            ps.setString(4, internalRequest.getReason());
            ps.setObject(5, internalRequest.getInspectionId());
            ps.setObject(6, internalRequest.getRequestedBy());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<InternalRequest> findById(Long requestId) {
        String sql = "SELECT * FROM internal_requests "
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

    public List<InternalRequest> findAll() {
        String sql = "SELECT * FROM internal_requests "
                + "ORDER BY request_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<InternalRequest> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(InternalRequest internalRequest) {
        String sql = "UPDATE internal_requests "
                + "SET item_id = ?, qty_requested = ?, floor_no = ?, reason = ?, inspection_id = ?, requested_by = ?, decision = ?, qty_approved = ?, decided_by = ?, decided_at = ?, delivery_task_id = ? "
                + "WHERE request_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, internalRequest.getItemId());
            ps.setObject(2, internalRequest.getQtyRequested());
            ps.setObject(3, internalRequest.getFloorNo());
            ps.setString(4, internalRequest.getReason());
            ps.setObject(5, internalRequest.getInspectionId());
            ps.setObject(6, internalRequest.getRequestedBy());
            ps.setString(7, JdbcUtil.name(internalRequest.getDecision()));
            ps.setObject(8, internalRequest.getQtyApproved());
            ps.setObject(9, internalRequest.getDecidedBy());
            ps.setObject(10, internalRequest.getDecidedAt());
            ps.setObject(11, internalRequest.getDeliveryTaskId());
            ps.setObject(12, internalRequest.getRequestId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long requestId) {
        String sql = "DELETE FROM internal_requests "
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
        String sql = "SELECT COUNT(*) FROM internal_requests";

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

    public List<InternalRequest> findPending() {
        String sql = "SELECT * FROM internal_requests "
                + "WHERE decision IS NULL "
                + "ORDER BY request_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<InternalRequest> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<InternalRequest> findByFloor(Short floorNo) {
        String sql = "SELECT * FROM internal_requests "
                + "WHERE floor_no = ? "
                + "ORDER BY request_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, floorNo);

            try (ResultSet rs = ps.executeQuery()) {
                List<InternalRequest> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean accept(Long requestId, Integer qtyApproved, Long decidedBy) {
        String sql = "UPDATE internal_requests "
                + "SET decision = 'ACCEPTED', qty_approved = ?, decided_by = ?, decided_at = now() "
                + "WHERE request_id = ? AND decision IS NULL";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, qtyApproved);
            ps.setObject(2, decidedBy);
            ps.setObject(3, requestId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean reject(Long requestId, Long decidedBy) {
        String sql = "UPDATE internal_requests "
                + "SET decision = 'REJECTED', decided_by = ?, decided_at = now() "
                + "WHERE request_id = ? AND decision IS NULL";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, decidedBy);
            ps.setObject(2, requestId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean linkDeliveryTask(Long requestId, Long taskId) {
        String sql = "UPDATE internal_requests "
                + "SET delivery_task_id = ? "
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

    /** Builds one internal request from the current row of the result. */
    private InternalRequest mapRow(ResultSet rs) throws SQLException {
        InternalRequest internalRequest = new InternalRequest();
        internalRequest.setRequestId(rs.getObject("request_id", Long.class));
        internalRequest.setRequestCode(rs.getString("request_code"));
        internalRequest.setItemId(rs.getObject("item_id", Long.class));
        internalRequest.setQtyRequested(rs.getObject("qty_requested", Integer.class));
        internalRequest.setFloorNo(JdbcUtil.getShort(rs, "floor_no"));
        internalRequest.setReason(rs.getString("reason"));
        internalRequest.setInspectionId(rs.getObject("inspection_id", Long.class));
        internalRequest.setRequestedBy(rs.getObject("requested_by", Long.class));
        internalRequest.setRequestedAt(rs.getObject("requested_at", OffsetDateTime.class));
        internalRequest.setDecision(JdbcUtil.getEnum(rs, "decision", Decision.class));
        internalRequest.setQtyApproved(rs.getObject("qty_approved", Integer.class));
        internalRequest.setDecidedBy(rs.getObject("decided_by", Long.class));
        internalRequest.setDecidedAt(rs.getObject("decided_at", OffsetDateTime.class));
        internalRequest.setDeliveryTaskId(rs.getObject("delivery_task_id", Long.class));
        return internalRequest;
    }
}
