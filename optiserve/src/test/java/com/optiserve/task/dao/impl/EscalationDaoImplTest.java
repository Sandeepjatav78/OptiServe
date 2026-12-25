package com.optiserve.task.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.support.FakeDb;
import com.optiserve.task.entity.Escalation;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class EscalationDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final EscalationDaoImpl dao = new EscalationDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Escalation());

        db.verifySql("INSERT INTO escalations (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("reason", "x");

        Escalation found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getReason());
        db.verifySql("SELECT * FROM escalations WHERE escalation_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Escalation> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM escalations ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM escalations WHERE");
    }

    @Test
    void findByTaskFiltersTheRows() throws SQLException {
        dao.findByTask(1L);

        db.verifySql("WHERE task_id = ?");
    }
}
