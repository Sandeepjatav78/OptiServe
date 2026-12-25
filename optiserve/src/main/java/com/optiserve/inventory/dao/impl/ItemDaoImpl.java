package com.optiserve.inventory.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.inventory.dao.ItemDao;
import com.optiserve.inventory.entity.Item;
import com.optiserve.inventory.entity.Sector;
import com.optiserve.inventory.entity.Unit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the items table with plain JDBC. */
public class ItemDaoImpl implements ItemDao {
    private final ConnectionProvider connections;

    public ItemDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Item insert(Item item) {
        String sql = "INSERT INTO items (name, category, unit, central_qty, min_threshold, floor_par_level) "
                + "VALUES (?, ?, ?, COALESCE(?, 0), ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, JdbcUtil.name(item.getCategory()));
            ps.setString(3, JdbcUtil.name(item.getUnit()));
            ps.setObject(4, item.getCentralQty());
            ps.setObject(5, item.getMinThreshold());
            ps.setObject(6, item.getFloorParLevel());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Item> findById(Long itemId) {
        String sql = "SELECT * FROM items "
                + "WHERE item_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, itemId);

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

    public List<Item> findAll() {
        String sql = "SELECT * FROM items "
                + "ORDER BY item_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Item> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Item item) {
        String sql = "UPDATE items "
                + "SET name = ?, category = ?, unit = ?, central_qty = ?, min_threshold = ?, floor_par_level = ? "
                + "WHERE item_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, JdbcUtil.name(item.getCategory()));
            ps.setString(3, JdbcUtil.name(item.getUnit()));
            ps.setObject(4, item.getCentralQty());
            ps.setObject(5, item.getMinThreshold());
            ps.setObject(6, item.getFloorParLevel());
            ps.setObject(7, item.getItemId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long itemId) {
        String sql = "DELETE FROM items "
                + "WHERE item_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, itemId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM items";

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

    public Optional<Item> findByItemCode(String itemCode) {
        String sql = "SELECT * FROM items "
                + "WHERE item_code = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, itemCode);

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

    public List<Item> findLowStock() {
        String sql = "SELECT * FROM items "
                + "WHERE central_qty < min_threshold "
                + "ORDER BY item_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Item> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean adjustCentralQty(Long itemId, Integer delta) {
        String sql = "UPDATE items "
                + "SET central_qty = central_qty + ? "
                + "WHERE item_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, delta);
            ps.setObject(2, itemId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one item from the current row of the result. */
    private Item mapRow(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setItemId(rs.getObject("item_id", Long.class));
        item.setItemCode(rs.getString("item_code"));
        item.setName(rs.getString("name"));
        item.setCategory(JdbcUtil.getEnum(rs, "category", Sector.class));
        item.setUnit(JdbcUtil.getEnum(rs, "unit", Unit.class));
        item.setCentralQty(rs.getObject("central_qty", Integer.class));
        item.setMinThreshold(rs.getObject("min_threshold", Integer.class));
        item.setFloorParLevel(rs.getObject("floor_par_level", Integer.class));
        return item;
    }
}
