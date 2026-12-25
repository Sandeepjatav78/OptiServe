package com.optiserve.notification.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.notification.entity.Notification;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class NotificationDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final NotificationDaoImpl dao = new NotificationDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Notification());

        db.verifySql("INSERT INTO notifications (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("message", "x");

        Notification found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getMessage());
        db.verifySql("SELECT * FROM notifications WHERE notification_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Notification> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM notifications ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM notifications WHERE");
    }

    @Test
    void findByUserFiltersTheRows() throws SQLException {
        dao.findByUser(1L);

        db.verifySql("WHERE user_id = ?");
    }
}
