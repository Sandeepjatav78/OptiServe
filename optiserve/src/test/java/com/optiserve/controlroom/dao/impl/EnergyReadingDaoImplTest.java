package com.optiserve.controlroom.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.controlroom.entity.EnergyReading;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

class EnergyReadingDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final EnergyReadingDaoImpl dao = new EnergyReadingDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new EnergyReading());

        db.verifySql("INSERT INTO energy_readings (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("remarks", "x");

        EnergyReading found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getRemarks());
        db.verifySql("SELECT * FROM energy_readings WHERE reading_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<EnergyReading> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM energy_readings ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM energy_readings WHERE");
    }

    @Test
    void findByDateFiltersTheRows() throws SQLException {
        dao.findByDate(LocalDate.of(2026, 1, 1));

        db.verifySql("WHERE reading_date = ?");
    }
}
