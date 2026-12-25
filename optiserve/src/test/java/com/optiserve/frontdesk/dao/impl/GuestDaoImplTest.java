package com.optiserve.frontdesk.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.frontdesk.entity.Guest;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class GuestDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final GuestDaoImpl dao = new GuestDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Guest());

        db.verifySql("INSERT INTO guests (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("full_name", "x");

        Guest found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getFullName());
        db.verifySql("SELECT * FROM guests WHERE guest_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Guest> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM guests ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM guests WHERE");
    }

    @Test
    void findByMobileFiltersTheRows() throws SQLException {
        dao.findByMobile("x");

        db.verifySql("WHERE mobile = ?");
    }
}
