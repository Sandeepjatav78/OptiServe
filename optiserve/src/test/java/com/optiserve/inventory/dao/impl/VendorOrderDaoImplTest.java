package com.optiserve.inventory.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.inventory.entity.VendorOrder;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class VendorOrderDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final VendorOrderDaoImpl dao = new VendorOrderDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new VendorOrder());

        db.verifySql("INSERT INTO vendor_orders (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("order_code", "x");

        VendorOrder found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getOrderCode());
        db.verifySql("SELECT * FROM vendor_orders WHERE order_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<VendorOrder> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM vendor_orders ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM vendor_orders WHERE");
    }

    @Test
    void findByVendorFiltersTheRows() throws SQLException {
        dao.findByVendor(1L);

        db.verifySql("WHERE vendor_id = ?");
    }
}
