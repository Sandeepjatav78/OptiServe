package com.optiserve.auth.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.auth.entity.UserFloor;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class UserFloorDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final UserFloorDaoImpl dao = new UserFloorDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new UserFloor());

        db.verifySql("INSERT INTO user_floors (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsObject("user_id", Long.class, 7L);

        UserFloor found = dao.findById(1L, (short) 1).orElseThrow();

        assertEquals(7L, found.getUserId());
        db.verifySql("SELECT * FROM user_floors WHERE user_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<UserFloor> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM user_floors ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L, (short) 1));
        db.verifySql("DELETE FROM user_floors WHERE");
    }

    @Test
    void findByUserFiltersTheRows() throws SQLException {
        dao.findByUser(1L);

        db.verifySql("WHERE user_id = ?");
    }
}
