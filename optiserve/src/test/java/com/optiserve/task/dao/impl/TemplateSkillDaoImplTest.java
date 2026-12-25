package com.optiserve.task.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.support.FakeDb;
import com.optiserve.task.entity.TemplateSkill;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class TemplateSkillDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final TemplateSkillDaoImpl dao = new TemplateSkillDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new TemplateSkill());

        db.verifySql("INSERT INTO template_skills (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsObject("template_id", Long.class, 7L);

        TemplateSkill found = dao.findById(1L, 1L).orElseThrow();

        assertEquals(7L, found.getTemplateId());
        db.verifySql("SELECT * FROM template_skills WHERE template_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<TemplateSkill> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM template_skills ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L, 1L));
        db.verifySql("DELETE FROM template_skills WHERE");
    }

    @Test
    void findByTemplateFiltersTheRows() throws SQLException {
        dao.findByTemplate(1L);

        db.verifySql("WHERE template_id = ?");
    }
}
