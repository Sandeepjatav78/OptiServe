package com.optiserve.inventory.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.inventory.dao.VendorOrderDao;
import com.optiserve.inventory.entity.OrderType;
import com.optiserve.inventory.entity.VendorOrder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the vendor_orders table with plain JDBC. */
public class VendorOrderDaoImpl implements VendorOrderDao {
    private final ConnectionProvider connections;

    public VendorOrderDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public VendorOrder insert(VendorOrder vendorOrder) {
        String sql = "INSERT INTO vendor_orders (item_id, vendor_id, order_type, qty_ordered, created_by) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, vendorOrder.getItemId());
            ps.setObject(2, vendorOrder.getVendorId());
            ps.setString(3, JdbcUtil.name(vendorOrder.getOrderType()));
            ps.setObject(4, vendorOrder.getQtyOrdered());
            ps.setObject(5, vendorOrder.getCreatedBy());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<VendorOrder> findById(Long orderId) {
        String sql = "SELECT * FROM vendor_orders "
                + "WHERE order_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, orderId);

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

    public List<VendorOrder> findAll() {
        String sql = "SELECT * FROM vendor_orders "
                + "ORDER BY order_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<VendorOrder> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(VendorOrder vendorOrder) {
        String sql = "UPDATE vendor_orders "
                + "SET item_id = ?, vendor_id = ?, order_type = ?, qty_ordered = ?, qty_received = ?, created_by = ?, vendor_assigned_at = ?, processing_at = ?, delivered_at = ? "
                + "WHERE order_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, vendorOrder.getItemId());
            ps.setObject(2, vendorOrder.getVendorId());
            ps.setString(3, JdbcUtil.name(vendorOrder.getOrderType()));
            ps.setObject(4, vendorOrder.getQtyOrdered());
            ps.setObject(5, vendorOrder.getQtyReceived());
            ps.setObject(6, vendorOrder.getCreatedBy());
            ps.setObject(7, vendorOrder.getVendorAssignedAt());
            ps.setObject(8, vendorOrder.getProcessingAt());
            ps.setObject(9, vendorOrder.getDeliveredAt());
            ps.setObject(10, vendorOrder.getOrderId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long orderId) {
        String sql = "DELETE FROM vendor_orders "
                + "WHERE order_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, orderId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM vendor_orders";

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

    public List<VendorOrder> findByVendor(Long vendorId) {
        String sql = "SELECT * FROM vendor_orders "
                + "WHERE vendor_id = ? "
                + "ORDER BY order_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, vendorId);

            try (ResultSet rs = ps.executeQuery()) {
                List<VendorOrder> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<VendorOrder> findByItem(Long itemId) {
        String sql = "SELECT * FROM vendor_orders "
                + "WHERE item_id = ? "
                + "ORDER BY order_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, itemId);

            try (ResultSet rs = ps.executeQuery()) {
                List<VendorOrder> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean markVendorAssigned(Long orderId) {
        String sql = "UPDATE vendor_orders "
                + "SET vendor_assigned_at = now() "
                + "WHERE order_id = ? AND vendor_assigned_at IS NULL";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, orderId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean markProcessing(Long orderId) {
        String sql = "UPDATE vendor_orders "
                + "SET processing_at = now() "
                + "WHERE order_id = ? AND processing_at IS NULL";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, orderId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean markDelivered(Long orderId, Integer qtyReceived) {
        String sql = "UPDATE vendor_orders "
                + "SET qty_received = ?, delivered_at = now() "
                + "WHERE order_id = ? AND delivered_at IS NULL";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, qtyReceived);
            ps.setObject(2, orderId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one vendor order from the current row of the result. */
    private VendorOrder mapRow(ResultSet rs) throws SQLException {
        VendorOrder vendorOrder = new VendorOrder();
        vendorOrder.setOrderId(rs.getObject("order_id", Long.class));
        vendorOrder.setOrderCode(rs.getString("order_code"));
        vendorOrder.setItemId(rs.getObject("item_id", Long.class));
        vendorOrder.setVendorId(rs.getObject("vendor_id", Long.class));
        vendorOrder.setOrderType(JdbcUtil.getEnum(rs, "order_type", OrderType.class));
        vendorOrder.setQtyOrdered(rs.getObject("qty_ordered", Integer.class));
        vendorOrder.setQtyReceived(rs.getObject("qty_received", Integer.class));
        vendorOrder.setCreatedBy(rs.getObject("created_by", Long.class));
        vendorOrder.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        vendorOrder.setVendorAssignedAt(rs.getObject("vendor_assigned_at", OffsetDateTime.class));
        vendorOrder.setProcessingAt(rs.getObject("processing_at", OffsetDateTime.class));
        vendorOrder.setDeliveredAt(rs.getObject("delivered_at", OffsetDateTime.class));
        return vendorOrder;
    }
}
