package com.optiserve.inventory.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.inventory.dao.VendorOrderDao;
import com.optiserve.inventory.entity.OrderType;
import com.optiserve.inventory.entity.VendorOrder;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the vendor_orders table. */
public class VendorOrderDaoImpl implements VendorOrderDao {

    private static final String SELECT = "SELECT * FROM vendor_orders";

    private final JdbcHelper jdbc;

    public VendorOrderDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public VendorOrder insert(VendorOrder row) {
        String sql = "INSERT INTO vendor_orders (item_id, vendor_id, order_type, qty_ordered, created_by) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getItemId(), row.getVendorId(), row.getOrderType(), row.getQtyOrdered(), row.getCreatedBy());
    }

    public Optional<VendorOrder> findById(Long orderId) {
        return jdbc.queryOne(SELECT + " WHERE order_id = ?", this::mapRow, orderId);
    }

    public List<VendorOrder> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY order_id", this::mapRow);
    }

    public boolean update(VendorOrder row) {
        String sql = "UPDATE vendor_orders SET item_id = ?, vendor_id = ?, order_type = ?, qty_ordered = ?, qty_received = ?, created_by = ?, vendor_assigned_at = ?, processing_at = ?, delivered_at = ? "
                + "WHERE order_id = ?";
        return jdbc.update(sql, row.getItemId(), row.getVendorId(), row.getOrderType(), row.getQtyOrdered(), row.getQtyReceived(), row.getCreatedBy(), row.getVendorAssignedAt(), row.getProcessingAt(), row.getDeliveredAt(), row.getOrderId()) > 0;
    }

    public boolean deleteById(Long orderId) {
        return jdbc.update("DELETE FROM vendor_orders WHERE order_id = ?", orderId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM vendor_orders");
    }

    public List<VendorOrder> findByVendor(Long vendorId) {
        return jdbc.queryList(SELECT + " WHERE vendor_id = ? ORDER BY order_id", this::mapRow, vendorId);
    }

    public List<VendorOrder> findByItem(Long itemId) {
        return jdbc.queryList(SELECT + " WHERE item_id = ? ORDER BY order_id", this::mapRow, itemId);
    }

    public boolean markVendorAssigned(Long orderId) {
        String sql = "UPDATE vendor_orders SET vendor_assigned_at = now() "
                + "WHERE order_id = ? AND vendor_assigned_at IS NULL";
        return jdbc.update(sql, orderId) > 0;
    }

    public boolean markProcessing(Long orderId) {
        String sql = "UPDATE vendor_orders SET processing_at = now() "
                + "WHERE order_id = ? AND processing_at IS NULL";
        return jdbc.update(sql, orderId) > 0;
    }

    public boolean markDelivered(Long orderId, Integer qtyReceived) {
        String sql = "UPDATE vendor_orders SET qty_received = ?, delivered_at = now() "
                + "WHERE order_id = ? AND delivered_at IS NULL";
        return jdbc.update(sql, qtyReceived, orderId) > 0;
    }

    /** Turns the current database row into an object. */
    private VendorOrder mapRow(ResultSet rs) throws SQLException {
        VendorOrder row = new VendorOrder();
        row.setOrderId(rs.getObject("order_id", Long.class));
        row.setOrderCode(rs.getString("order_code"));
        row.setItemId(rs.getObject("item_id", Long.class));
        row.setVendorId(rs.getObject("vendor_id", Long.class));
        row.setOrderType(JdbcHelper.getEnum(rs, "order_type", OrderType.class));
        row.setQtyOrdered(rs.getObject("qty_ordered", Integer.class));
        row.setQtyReceived(rs.getObject("qty_received", Integer.class));
        row.setCreatedBy(rs.getObject("created_by", Long.class));
        row.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        row.setVendorAssignedAt(rs.getObject("vendor_assigned_at", OffsetDateTime.class));
        row.setProcessingAt(rs.getObject("processing_at", OffsetDateTime.class));
        row.setDeliveredAt(rs.getObject("delivered_at", OffsetDateTime.class));
        return row;
    }
}
