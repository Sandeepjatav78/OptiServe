package com.optiserve.task.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.support.FakeDb;
import com.optiserve.task.entity.Task;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class TaskDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final TaskDaoImpl dao = new TaskDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Task());

        db.verifySql("INSERT INTO tasks (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("task_code", "x");

        Task found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getTaskCode());
        db.verifySql("SELECT * FROM tasks WHERE task_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Task> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM tasks ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM tasks WHERE");
    }

    @Test
    void findByTaskCodeFiltersTheRows() throws SQLException {
        dao.findByTaskCode("x");

        db.verifySql("WHERE task_code = ?");
    }
}
