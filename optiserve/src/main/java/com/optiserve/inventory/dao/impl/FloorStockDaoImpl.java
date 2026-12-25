package com.optiserve.inventory.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.inventory.dao.FloorStockDao;
import com.optiserve.inventory.entity.FloorStock;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the floor_stock table with plain JDBC. */
public class FloorStockDaoImpl implements FloorStockDao {
    private final ConnectionProvider connections;

    public FloorStockDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public FloorStock insert(FloorStock floorStock) {
        String sql = "INSERT INTO floor_stock (item_id, floor_no, qty) "
                + "VALUES (?, ?, COALESCE(?, 0)) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, floorStock.getItemId());
            ps.setObject(2, floorStock.getFloorNo());
            ps.setObject(3, floorStock.getQty());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<FloorStock> findById(Long itemId, Short floorNo) {
        String sql = "SELECT * FROM floor_stock "
                + "WHERE item_id = ? AND floor_no = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, itemId);
            ps.setObject(2, floorNo);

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

    public List<FloorStock> findAll() {
        String sql = "SELECT * FROM floor_stock "
                + "ORDER BY floor_no, item_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<FloorStock> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(FloorStock floorStock) {
        String sql = "UPDATE floor_stock "
                + "SET qty = ? "
                + "WHERE item_id = ? AND floor_no = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, floorStock.getQty());
            ps.setObject(2, floorStock.getItemId());
            ps.setObject(3, floorStock.getFloorNo());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long itemId, Short floorNo) {
        String sql = "DELETE FROM floor_stock "
                + "WHERE item_id = ? AND floor_no = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, itemId);
            ps.setObject(2, floorNo);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM floor_stock";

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

    public List<FloorStock> findByFloor(Short floorNo) {
        String sql = "SELECT * FROM floor_stock "
                + "WHERE floor_no = ? "
                + "ORDER BY floor_no, item_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, floorNo);

            try (ResultSet rs = ps.executeQuery()) {
                List<FloorStock> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<FloorStock> findByItem(Long itemId) {
        String sql = "SELECT * FROM floor_stock "
                + "WHERE item_id = ? "
                + "ORDER BY floor_no, item_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, itemId);

            try (ResultSet rs = ps.executeQuery()) {
                List<FloorStock> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean updateQty(Long itemId, Short floorNo, Integer qty) {
        String sql = "UPDATE floor_stock "
                + "SET qty = ? "
                + "WHERE item_id = ? AND floor_no = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, qty);
            ps.setObject(2, itemId);
            ps.setObject(3, floorNo);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one floor stock from the current row of the result. */
    private FloorStock mapRow(ResultSet rs) throws SQLException {
        FloorStock floorStock = new FloorStock();
        floorStock.setItemId(rs.getObject("item_id", Long.class));
        floorStock.setFloorNo(JdbcUtil.getShort(rs, "floor_no"));
        floorStock.setQty(rs.getObject("qty", Integer.class));
        return floorStock;
    }
}
