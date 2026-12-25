package com.optiserve.engine.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.engine.entity.EngineSetting;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class EngineSettingDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final EngineSettingDaoImpl dao = new EngineSettingDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new EngineSetting());

        db.verifySql("INSERT INTO engine_settings (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsObject("updated_by", Long.class, 7L);

        EngineSetting found = dao.findById((short) 1).orElseThrow();

        assertEquals(7L, found.getUpdatedBy());
        db.verifySql("SELECT * FROM engine_settings WHERE settings_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<EngineSetting> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM engine_settings ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById((short) 1));
        db.verifySql("DELETE FROM engine_settings WHERE");
    }

    @Test
    void getSettingsFiltersTheRows() throws SQLException {
        dao.getSettings();

        db.verifySql("WHERE settings_id = 1");
    }
}
