package com.optiserve.inventory.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.inventory.entity.Sector;
import com.optiserve.inventory.entity.Vendor;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class VendorDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final VendorDaoImpl dao = new VendorDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Vendor());

        db.verifySql("INSERT INTO vendors (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("name", "x");

        Vendor found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getName());
        db.verifySql("SELECT * FROM vendors WHERE vendor_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Vendor> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM vendors ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM vendors WHERE");
    }

    @Test
    void findBySectorFiltersTheRows() throws SQLException {
        dao.findBySector(Sector.LINEN);

        db.verifySql("WHERE sector = ?");
    }
}
