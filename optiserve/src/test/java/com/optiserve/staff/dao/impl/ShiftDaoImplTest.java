package com.optiserve.staff.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.staff.entity.Shift;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class ShiftDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final ShiftDaoImpl dao = new ShiftDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Shift());

        db.verifySql("INSERT INTO shifts (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("name", "x");

        Shift found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getName());
        db.verifySql("SELECT * FROM shifts WHERE shift_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Shift> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM shifts ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM shifts WHERE");
    }

    @Test
    void findByNameFiltersTheRows() throws SQLException {
        dao.findByName("x");

        db.verifySql("WHERE name = ?");
    }
}
