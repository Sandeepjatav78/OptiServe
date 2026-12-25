package com.optiserve.task.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.support.FakeDb;
import com.optiserve.task.entity.TaskHistory;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class TaskHistoryDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final TaskHistoryDaoImpl dao = new TaskHistoryDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new TaskHistory());

        db.verifySql("INSERT INTO task_history (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("note", "x");

        TaskHistory found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getNote());
        db.verifySql("SELECT * FROM task_history WHERE history_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<TaskHistory> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM task_history ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM task_history WHERE");
    }

    @Test
    void findByTaskFiltersTheRows() throws SQLException {
        dao.findByTask(1L);

        db.verifySql("WHERE task_id = ?");
    }
}
