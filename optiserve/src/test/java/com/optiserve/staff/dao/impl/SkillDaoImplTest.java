package com.optiserve.staff.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.staff.entity.Skill;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class SkillDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final SkillDaoImpl dao = new SkillDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Skill());

        db.verifySql("INSERT INTO skills (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("name", "x");

        Skill found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getName());
        db.verifySql("SELECT * FROM skills WHERE skill_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Skill> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM skills ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM skills WHERE");
    }

    @Test
    void findByNameFiltersTheRows() throws SQLException {
        dao.findByName("x");

        db.verifySql("WHERE name = ?");
    }
}
