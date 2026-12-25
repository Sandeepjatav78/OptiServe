package com.optiserve.engine.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.engine.entity.AssignmentScore;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class AssignmentScoreDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final AssignmentScoreDaoImpl dao = new AssignmentScoreDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new AssignmentScore());

        db.verifySql("INSERT INTO assignment_scores (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsObject("assignment_id", Long.class, 7L);

        AssignmentScore found = dao.findById(1L).orElseThrow();

        assertEquals(7L, found.getAssignmentId());
        db.verifySql("SELECT * FROM assignment_scores WHERE assignment_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<AssignmentScore> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM assignment_scores ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM assignment_scores WHERE");
    }
}
