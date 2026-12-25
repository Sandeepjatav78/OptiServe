package com.optiserve.frontdesk.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.frontdesk.entity.Room;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class RoomDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final RoomDaoImpl dao = new RoomDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Room());

        db.verifySql("INSERT INTO rooms (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsObject("room_no", Integer.class, 7);

        Room found = dao.findById(1).orElseThrow();

        assertEquals(7, found.getRoomNo());
        db.verifySql("SELECT * FROM rooms WHERE room_no = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Room> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM rooms ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1));
        db.verifySql("DELETE FROM rooms WHERE");
    }

    @Test
    void findByFloorFiltersTheRows() throws SQLException {
        dao.findByFloor((short) 1);

        db.verifySql("WHERE floor_no = ?");
    }
}
