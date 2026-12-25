package com.optiserve.frontdesk.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.frontdesk.entity.Inspection;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class InspectionDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final InspectionDaoImpl dao = new InspectionDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Inspection());

        db.verifySql("INSERT INTO inspections (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("inspection_code", "x");

        Inspection found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getInspectionCode());
        db.verifySql("SELECT * FROM inspections WHERE inspection_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Inspection> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM inspections ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM inspections WHERE");
    }

    @Test
    void findByRoomFiltersTheRows() throws SQLException {
        dao.findByRoom(1);

        db.verifySql("WHERE room_no = ?");
    }
}
