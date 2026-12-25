package com.optiserve.auth.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.auth.entity.User;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class UserDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final UserDaoImpl dao = new UserDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new User());

        db.verifySql("INSERT INTO users (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("username", "x");

        User found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getUsername());
        db.verifySql("SELECT * FROM users WHERE user_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<User> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM users ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM users WHERE");
    }

    @Test
    void findByUsernameFiltersTheRows() throws SQLException {
        dao.findByUsername("x");

        db.verifySql("WHERE username = ?");
    }
}
