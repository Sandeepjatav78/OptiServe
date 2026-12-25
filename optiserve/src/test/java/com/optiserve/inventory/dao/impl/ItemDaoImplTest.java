package com.optiserve.inventory.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.inventory.entity.Item;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class ItemDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final ItemDaoImpl dao = new ItemDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Item());

        db.verifySql("INSERT INTO items (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("item_code", "x");

        Item found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getItemCode());
        db.verifySql("SELECT * FROM items WHERE item_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Item> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM items ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM items WHERE");
    }

    @Test
    void findByItemCodeFiltersTheRows() throws SQLException {
        dao.findByItemCode("x");

        db.verifySql("WHERE item_code = ?");
    }
}
