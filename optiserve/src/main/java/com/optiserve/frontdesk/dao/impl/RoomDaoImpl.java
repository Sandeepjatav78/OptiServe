package com.optiserve.frontdesk.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.frontdesk.dao.RoomDao;
import com.optiserve.frontdesk.entity.Room;
import com.optiserve.frontdesk.entity.RoomStatus;
import com.optiserve.frontdesk.entity.RoomType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the rooms table with plain JDBC. */
public class RoomDaoImpl implements RoomDao {
    private final ConnectionProvider connections;

    public RoomDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Room insert(Room room) {
        String sql = "INSERT INTO rooms (room_no, floor_no, room_type, status) "
                + "VALUES (?, ?, ?, COALESCE(?, 'AVAILABLE')) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, room.getRoomNo());
            ps.setObject(2, room.getFloorNo());
            ps.setString(3, JdbcUtil.name(room.getRoomType()));
            ps.setString(4, JdbcUtil.name(room.getStatus()));

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Room> findById(Integer roomNo) {
        String sql = "SELECT * FROM rooms "
                + "WHERE room_no = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, roomNo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Room> findAll() {
        String sql = "SELECT * FROM rooms "
                + "ORDER BY room_no";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Room> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Room room) {
        String sql = "UPDATE rooms "
                + "SET floor_no = ?, room_type = ?, status = ? "
                + "WHERE room_no = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, room.getFloorNo());
            ps.setString(2, JdbcUtil.name(room.getRoomType()));
            ps.setString(3, JdbcUtil.name(room.getStatus()));
            ps.setObject(4, room.getRoomNo());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Integer roomNo) {
        String sql = "DELETE FROM rooms "
                + "WHERE room_no = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, roomNo);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM rooms";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Room> findByFloor(Short floorNo) {
        String sql = "SELECT * FROM rooms "
                + "WHERE floor_no = ? "
                + "ORDER BY room_no";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, floorNo);

            try (ResultSet rs = ps.executeQuery()) {
                List<Room> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Room> findByStatus(RoomStatus status) {
        String sql = "SELECT * FROM rooms "
                + "WHERE status = ? "
                + "ORDER BY room_no";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, JdbcUtil.name(status));

            try (ResultSet rs = ps.executeQuery()) {
                List<Room> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean updateStatus(Integer roomNo, RoomStatus status) {
        String sql = "UPDATE rooms "
                + "SET status = ? "
                + "WHERE room_no = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, JdbcUtil.name(status));
            ps.setObject(2, roomNo);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one room from the current row of the result. */
    private Room mapRow(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setRoomNo(rs.getObject("room_no", Integer.class));
        room.setFloorNo(JdbcUtil.getShort(rs, "floor_no"));
        room.setRoomType(JdbcUtil.getEnum(rs, "room_type", RoomType.class));
        room.setStatus(JdbcUtil.getEnum(rs, "status", RoomStatus.class));
        return room;
    }
}
