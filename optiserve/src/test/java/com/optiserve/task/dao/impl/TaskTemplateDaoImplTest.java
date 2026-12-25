package com.optiserve.task.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.support.FakeDb;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class TaskTemplateDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final TaskTemplateDaoImpl dao = new TaskTemplateDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new TaskTemplate());

        db.verifySql("INSERT INTO task_templates (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("name", "x");

        TaskTemplate found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getName());
        db.verifySql("SELECT * FROM task_templates WHERE template_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<TaskTemplate> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM task_templates ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM task_templates WHERE");
    }

    @Test
    void findByCategoryFiltersTheRows() throws SQLException {
        dao.findByCategory(TemplateCategory.HOUSEKEEPING);

        db.verifySql("WHERE category = ?");
    }
}
