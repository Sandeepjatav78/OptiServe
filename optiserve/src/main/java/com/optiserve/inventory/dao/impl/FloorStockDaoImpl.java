package com.optiserve.inventory.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.inventory.dao.FloorStockDao;
import com.optiserve.inventory.entity.FloorStock;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** JDBC code for the floor_stock table. */
public class FloorStockDaoImpl implements FloorStockDao {

    private static final String SELECT = "SELECT * FROM floor_stock";

    private final JdbcHelper jdbc;

    public FloorStockDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public FloorStock insert(FloorStock row) {
        String sql = "INSERT INTO floor_stock (item_id, floor_no, qty) "
                + "VALUES (?, ?, COALESCE(?, 0)) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getItemId(), row.getFloorNo(), row.getQty());
    }

    public Optional<FloorStock> findById(Long itemId, Short floorNo) {
        return jdbc.queryOne(SELECT + " WHERE item_id = ? AND floor_no = ?", this::mapRow, itemId, floorNo);
    }

    public List<FloorStock> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY floor_no, item_id", this::mapRow);
    }

    public boolean update(FloorStock row) {
        String sql = "UPDATE floor_stock SET qty = ? "
                + "WHERE item_id = ? AND floor_no = ?";
        return jdbc.update(sql, row.getQty(), row.getItemId(), row.getFloorNo()) > 0;
    }

    public boolean deleteById(Long itemId, Short floorNo) {
        return jdbc.update("DELETE FROM floor_stock WHERE item_id = ? AND floor_no = ?", itemId, floorNo) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM floor_stock");
    }

    public List<FloorStock> findByFloor(Short floorNo) {
        return jdbc.queryList(SELECT + " WHERE floor_no = ? ORDER BY floor_no, item_id", this::mapRow, floorNo);
    }

    public List<FloorStock> findByItem(Long itemId) {
        return jdbc.queryList(SELECT + " WHERE item_id = ? ORDER BY floor_no, item_id", this::mapRow, itemId);
    }

    public boolean updateQty(Long itemId, Short floorNo, Integer qty) {
        String sql = "UPDATE floor_stock SET qty = ? "
                + "WHERE item_id = ? AND floor_no = ?";
        return jdbc.update(sql, qty, itemId, floorNo) > 0;
    }

    /** Turns the current database row into an object. */
    private FloorStock mapRow(ResultSet rs) throws SQLException {
        FloorStock row = new FloorStock();
        row.setItemId(rs.getObject("item_id", Long.class));
        row.setFloorNo(JdbcHelper.getShort(rs, "floor_no"));
        row.setQty(rs.getObject("qty", Integer.class));
        return row;
    }
}
