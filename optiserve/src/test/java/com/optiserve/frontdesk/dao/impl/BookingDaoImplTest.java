package com.optiserve.frontdesk.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.frontdesk.entity.Booking;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class BookingDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final BookingDaoImpl dao = new BookingDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Booking());

        db.verifySql("INSERT INTO bookings (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("booking_code", "x");

        Booking found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getBookingCode());
        db.verifySql("SELECT * FROM bookings WHERE booking_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Booking> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM bookings ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM bookings WHERE");
    }

    @Test
    void findByBookingCodeFiltersTheRows() throws SQLException {
        dao.findByBookingCode("x");

        db.verifySql("WHERE booking_code = ?");
    }
}
