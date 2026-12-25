package com.optiserve.inventory.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.inventory.entity.InternalRequest;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class InternalRequestDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final InternalRequestDaoImpl dao = new InternalRequestDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new InternalRequest());

        db.verifySql("INSERT INTO internal_requests (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("request_code", "x");

        InternalRequest found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getRequestCode());
        db.verifySql("SELECT * FROM internal_requests WHERE request_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<InternalRequest> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM internal_requests ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM internal_requests WHERE");
    }

    @Test
    void findPendingFiltersTheRows() throws SQLException {
        dao.findPending();

        db.verifySql("WHERE decision IS NULL");
    }
}
