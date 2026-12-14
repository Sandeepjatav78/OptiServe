package com.optiserve.inventory.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.inventory.dao.InternalRequestDao;
import com.optiserve.inventory.entity.Decision;
import com.optiserve.inventory.entity.InternalRequest;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the internal_requests table. */
public class InternalRequestDaoImpl implements InternalRequestDao {

    private static final String SELECT = "SELECT * FROM internal_requests";

    private final JdbcHelper jdbc;

    public InternalRequestDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public InternalRequest insert(InternalRequest row) {
        String sql = "INSERT INTO internal_requests (item_id, qty_requested, floor_no, reason, inspection_id, requested_by) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getItemId(), row.getQtyRequested(), row.getFloorNo(), row.getReason(), row.getInspectionId(), row.getRequestedBy());
    }

    public Optional<InternalRequest> findById(Long requestId) {
        return jdbc.queryOne(SELECT + " WHERE request_id = ?", this::mapRow, requestId);
    }

    public List<InternalRequest> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY request_id", this::mapRow);
    }

    public boolean update(InternalRequest row) {
        String sql = "UPDATE internal_requests SET item_id = ?, qty_requested = ?, floor_no = ?, reason = ?, inspection_id = ?, requested_by = ?, decision = ?, qty_approved = ?, decided_by = ?, decided_at = ?, delivery_task_id = ? "
                + "WHERE request_id = ?";
        return jdbc.update(sql, row.getItemId(), row.getQtyRequested(), row.getFloorNo(), row.getReason(), row.getInspectionId(), row.getRequestedBy(), row.getDecision(), row.getQtyApproved(), row.getDecidedBy(), row.getDecidedAt(), row.getDeliveryTaskId(), row.getRequestId()) > 0;
    }

    public boolean deleteById(Long requestId) {
        return jdbc.update("DELETE FROM internal_requests WHERE request_id = ?", requestId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM internal_requests");
    }

    public List<InternalRequest> findPending() {
        return jdbc.queryList(SELECT + " WHERE decision IS NULL ORDER BY request_id", this::mapRow);
    }

    public List<InternalRequest> findByFloor(Short floorNo) {
        return jdbc.queryList(SELECT + " WHERE floor_no = ? ORDER BY request_id", this::mapRow, floorNo);
    }

    public boolean accept(Long requestId, Integer qtyApproved, Long decidedBy) {
        String sql = "UPDATE internal_requests SET decision = 'ACCEPTED', qty_approved = ?, decided_by = ?, decided_at = now() "
                + "WHERE request_id = ? AND decision IS NULL";
        return jdbc.update(sql, qtyApproved, decidedBy, requestId) > 0;
    }

    public boolean reject(Long requestId, Long decidedBy) {
        String sql = "UPDATE internal_requests SET decision = 'REJECTED', decided_by = ?, decided_at = now() "
                + "WHERE request_id = ? AND decision IS NULL";
        return jdbc.update(sql, decidedBy, requestId) > 0;
    }

    public boolean linkDeliveryTask(Long requestId, Long taskId) {
        String sql = "UPDATE internal_requests SET delivery_task_id = ? "
                + "WHERE request_id = ?";
        return jdbc.update(sql, taskId, requestId) > 0;
    }

    /** Turns the current database row into an object. */
    private InternalRequest mapRow(ResultSet rs) throws SQLException {
        InternalRequest row = new InternalRequest();
        row.setRequestId(rs.getObject("request_id", Long.class));
        row.setRequestCode(rs.getString("request_code"));
        row.setItemId(rs.getObject("item_id", Long.class));
        row.setQtyRequested(rs.getObject("qty_requested", Integer.class));
        row.setFloorNo(JdbcHelper.getShort(rs, "floor_no"));
        row.setReason(rs.getString("reason"));
        row.setInspectionId(rs.getObject("inspection_id", Long.class));
        row.setRequestedBy(rs.getObject("requested_by", Long.class));
        row.setRequestedAt(rs.getObject("requested_at", OffsetDateTime.class));
        row.setDecision(JdbcHelper.getEnum(rs, "decision", Decision.class));
        row.setQtyApproved(rs.getObject("qty_approved", Integer.class));
        row.setDecidedBy(rs.getObject("decided_by", Long.class));
        row.setDecidedAt(rs.getObject("decided_at", OffsetDateTime.class));
        row.setDeliveryTaskId(rs.getObject("delivery_task_id", Long.class));
        return row;
    }
}
