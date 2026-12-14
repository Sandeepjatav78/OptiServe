package com.optiserve.frontdesk.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.frontdesk.entity.RoomStatus;
import com.optiserve.frontdesk.entity.RoomType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** JDBC code for the rooms table. */
public class RoomDaoImpl implements RoomDao {

    private static final String SELECT = "SELECT * FROM rooms";

    private final JdbcHelper jdbc;

    public RoomDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Room insert(Room row) {
        String sql = "INSERT INTO rooms (room_no, floor_no, room_type, status) "
                + "VALUES (?, ?, ?, COALESCE(?, 'AVAILABLE')) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getRoomNo(), row.getFloorNo(), row.getRoomType(), row.getStatus());
    }

    public Optional<Room> findById(Integer roomNo) {
        return jdbc.queryOne(SELECT + " WHERE room_no = ?", this::mapRow, roomNo);
    }

    public List<Room> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY room_no", this::mapRow);
    }

    public boolean update(Room row) {
        String sql = "UPDATE rooms SET floor_no = ?, room_type = ?, status = ? "
                + "WHERE room_no = ?";
        return jdbc.update(sql, row.getFloorNo(), row.getRoomType(), row.getStatus(), row.getRoomNo()) > 0;
    }

    public boolean deleteById(Integer roomNo) {
        return jdbc.update("DELETE FROM rooms WHERE room_no = ?", roomNo) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM rooms");
    }

    public List<Room> findByFloor(Short floorNo) {
        return jdbc.queryList(SELECT + " WHERE floor_no = ? ORDER BY room_no", this::mapRow, floorNo);
    }

    public List<Room> findByStatus(RoomStatus status) {
        return jdbc.queryList(SELECT + " WHERE status = ? ORDER BY room_no", this::mapRow, status);
    }

    public boolean updateStatus(Integer roomNo, RoomStatus status) {
        String sql = "UPDATE rooms SET status = ? "
                + "WHERE room_no = ?";
        return jdbc.update(sql, status, roomNo) > 0;
    }

    /** Turns the current database row into an object. */
    private Room mapRow(ResultSet rs) throws SQLException {
        Room row = new Room();
        row.setRoomNo(rs.getObject("room_no", Integer.class));
        row.setFloorNo(JdbcHelper.getShort(rs, "floor_no"));
        row.setRoomType(JdbcHelper.getEnum(rs, "room_type", RoomType.class));
        row.setStatus(JdbcHelper.getEnum(rs, "status", RoomStatus.class));
        return row;
    }
}
