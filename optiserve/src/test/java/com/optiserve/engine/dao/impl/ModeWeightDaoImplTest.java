package com.optiserve.engine.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.engine.entity.EngineMode;
import com.optiserve.engine.entity.ModeWeight;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class ModeWeightDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final ModeWeightDaoImpl dao = new ModeWeightDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new ModeWeight());

        db.verifySql("INSERT INTO mode_weights (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsShort("skill_pct", (short) 7);

        ModeWeight found = dao.findById(EngineMode.SKILL_PRIORITY).orElseThrow();

        assertEquals((short) 7, found.getSkillPct());
        db.verifySql("SELECT * FROM mode_weights WHERE mode = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<ModeWeight> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM mode_weights ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(EngineMode.SKILL_PRIORITY));
        db.verifySql("DELETE FROM mode_weights WHERE");
    }
}
