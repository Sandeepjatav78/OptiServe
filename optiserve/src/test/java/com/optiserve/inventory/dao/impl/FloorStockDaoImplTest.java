package com.optiserve.inventory.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.inventory.entity.FloorStock;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class FloorStockDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final FloorStockDaoImpl dao = new FloorStockDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new FloorStock());

        db.verifySql("INSERT INTO floor_stock (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsObject("item_id", Long.class, 7L);

        FloorStock found = dao.findById(1L, (short) 1).orElseThrow();

        assertEquals(7L, found.getItemId());
        db.verifySql("SELECT * FROM floor_stock WHERE item_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<FloorStock> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM floor_stock ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L, (short) 1));
        db.verifySql("DELETE FROM floor_stock WHERE");
    }

    @Test
    void findByFloorFiltersTheRows() throws SQLException {
        dao.findByFloor((short) 1);

        db.verifySql("WHERE floor_no = ?");
    }
}
