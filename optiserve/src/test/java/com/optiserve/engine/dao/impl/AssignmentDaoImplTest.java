package com.optiserve.engine.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.engine.entity.Assignment;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class AssignmentDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final AssignmentDaoImpl dao = new AssignmentDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Assignment());

        db.verifySql("INSERT INTO assignments (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("override_reason", "x");

        Assignment found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getOverrideReason());
        db.verifySql("SELECT * FROM assignments WHERE assignment_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Assignment> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM assignments ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM assignments WHERE");
    }

    @Test
    void findByTaskFiltersTheRows() throws SQLException {
        dao.findByTask(1L);

        db.verifySql("WHERE task_id = ?");
    }
}
