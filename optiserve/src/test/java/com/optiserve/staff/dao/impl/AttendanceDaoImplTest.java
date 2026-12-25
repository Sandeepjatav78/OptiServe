package com.optiserve.staff.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.staff.entity.Attendance;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

class AttendanceDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final AttendanceDaoImpl dao = new AttendanceDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Attendance());

        db.verifySql("INSERT INTO attendance (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsObject("attendance_id", Long.class, 7L);

        Attendance found = dao.findById(1L).orElseThrow();

        assertEquals(7L, found.getAttendanceId());
        db.verifySql("SELECT * FROM attendance WHERE attendance_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Attendance> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM attendance ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM attendance WHERE");
    }

    @Test
    void findByDateFiltersTheRows() throws SQLException {
        dao.findByDate(LocalDate.of(2026, 1, 1));

        db.verifySql("WHERE att_date = ?");
    }
}
