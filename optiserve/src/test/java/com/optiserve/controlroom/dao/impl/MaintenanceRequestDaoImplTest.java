package com.optiserve.controlroom.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.controlroom.entity.MaintenanceRequest;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class MaintenanceRequestDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final MaintenanceRequestDaoImpl dao = new MaintenanceRequestDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new MaintenanceRequest());

        db.verifySql("INSERT INTO maintenance_requests (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("request_code", "x");

        MaintenanceRequest found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getRequestCode());
        db.verifySql("SELECT * FROM maintenance_requests WHERE request_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<MaintenanceRequest> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM maintenance_requests ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM maintenance_requests WHERE");
    }

    @Test
    void findByRoomFiltersTheRows() throws SQLException {
        dao.findByRoom(1);

        db.verifySql("WHERE room_no = ?");
    }
}
