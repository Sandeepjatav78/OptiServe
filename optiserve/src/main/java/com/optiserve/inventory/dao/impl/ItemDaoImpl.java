package com.optiserve.inventory.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.inventory.dao.ItemDao;
import com.optiserve.inventory.entity.Item;
import com.optiserve.inventory.entity.Sector;
import com.optiserve.inventory.entity.Unit;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** JDBC code for the items table. */
public class ItemDaoImpl implements ItemDao {

    private static final String SELECT = "SELECT * FROM items";

    private final JdbcHelper jdbc;

    public ItemDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Item insert(Item row) {
        String sql = "INSERT INTO items (name, category, unit, central_qty, min_threshold, floor_par_level) "
                + "VALUES (?, ?, ?, COALESCE(?, 0), ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getName(), row.getCategory(), row.getUnit(), row.getCentralQty(), row.getMinThreshold(), row.getFloorParLevel());
    }

    public Optional<Item> findById(Long itemId) {
        return jdbc.queryOne(SELECT + " WHERE item_id = ?", this::mapRow, itemId);
    }

    public List<Item> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY item_id", this::mapRow);
    }

    public boolean update(Item row) {
        String sql = "UPDATE items SET name = ?, category = ?, unit = ?, central_qty = ?, min_threshold = ?, floor_par_level = ? "
                + "WHERE item_id = ?";
        return jdbc.update(sql, row.getName(), row.getCategory(), row.getUnit(), row.getCentralQty(), row.getMinThreshold(), row.getFloorParLevel(), row.getItemId()) > 0;
    }

    public boolean deleteById(Long itemId) {
        return jdbc.update("DELETE FROM items WHERE item_id = ?", itemId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM items");
    }

    public Optional<Item> findByItemCode(String itemCode) {
        return jdbc.queryOne(SELECT + " WHERE item_code = ?", this::mapRow, itemCode);
    }

    public List<Item> findLowStock() {
        return jdbc.queryList(SELECT + " WHERE central_qty < min_threshold ORDER BY item_id", this::mapRow);
    }

    public boolean adjustCentralQty(Long itemId, Integer delta) {
        String sql = "UPDATE items SET central_qty = central_qty + ? "
                + "WHERE item_id = ?";
        return jdbc.update(sql, delta, itemId) > 0;
    }

    /** Turns the current database row into an object. */
    private Item mapRow(ResultSet rs) throws SQLException {
        Item row = new Item();
        row.setItemId(rs.getObject("item_id", Long.class));
        row.setItemCode(rs.getString("item_code"));
        row.setName(rs.getString("name"));
        row.setCategory(JdbcHelper.getEnum(rs, "category", Sector.class));
        row.setUnit(JdbcHelper.getEnum(rs, "unit", Unit.class));
        row.setCentralQty(rs.getObject("central_qty", Integer.class));
        row.setMinThreshold(rs.getObject("min_threshold", Integer.class));
        row.setFloorParLevel(rs.getObject("floor_par_level", Integer.class));
        return row;
    }
}
