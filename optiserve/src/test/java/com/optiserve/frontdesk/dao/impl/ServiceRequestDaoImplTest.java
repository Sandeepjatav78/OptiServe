package com.optiserve.frontdesk.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.frontdesk.entity.ServiceRequest;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class ServiceRequestDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final ServiceRequestDaoImpl dao = new ServiceRequestDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new ServiceRequest());

        db.verifySql("INSERT INTO service_requests (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("request_code", "x");

        ServiceRequest found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getRequestCode());
        db.verifySql("SELECT * FROM service_requests WHERE request_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<ServiceRequest> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM service_requests ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM service_requests WHERE");
    }

    @Test
    void findByBookingFiltersTheRows() throws SQLException {
        dao.findByBooking(1L);

        db.verifySql("WHERE booking_id = ?");
    }
}
