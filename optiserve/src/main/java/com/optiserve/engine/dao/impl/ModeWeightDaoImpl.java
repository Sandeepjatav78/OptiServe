package com.optiserve.engine.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.engine.dao.ModeWeightDao;
import com.optiserve.engine.entity.EngineMode;
import com.optiserve.engine.entity.ModeWeight;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the mode_weights table with plain JDBC. */
public class ModeWeightDaoImpl implements ModeWeightDao {
    private final ConnectionProvider connections;

    public ModeWeightDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public ModeWeight insert(ModeWeight modeWeight) {
        String sql = "INSERT INTO mode_weights (mode, skill_pct, floor_proximity_pct, pending_workload_pct, shift_buffer_pct, room_priority_pct) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, JdbcUtil.name(modeWeight.getMode()));
            ps.setObject(2, modeWeight.getSkillPct());
            ps.setObject(3, modeWeight.getFloorProximityPct());
            ps.setObject(4, modeWeight.getPendingWorkloadPct());
            ps.setObject(5, modeWeight.getShiftBufferPct());
            ps.setObject(6, modeWeight.getRoomPriorityPct());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<ModeWeight> findById(EngineMode mode) {
        String sql = "SELECT * FROM mode_weights "
                + "WHERE mode = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, JdbcUtil.name(mode));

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

    public List<ModeWeight> findAll() {
        String sql = "SELECT * FROM mode_weights "
                + "ORDER BY mode";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<ModeWeight> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(ModeWeight modeWeight) {
        String sql = "UPDATE mode_weights "
                + "SET skill_pct = ?, floor_proximity_pct = ?, pending_workload_pct = ?, shift_buffer_pct = ?, room_priority_pct = ? "
                + "WHERE mode = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, modeWeight.getSkillPct());
            ps.setObject(2, modeWeight.getFloorProximityPct());
            ps.setObject(3, modeWeight.getPendingWorkloadPct());
            ps.setObject(4, modeWeight.getShiftBufferPct());
            ps.setObject(5, modeWeight.getRoomPriorityPct());
            ps.setString(6, JdbcUtil.name(modeWeight.getMode()));

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(EngineMode mode) {
        String sql = "DELETE FROM mode_weights "
                + "WHERE mode = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, JdbcUtil.name(mode));

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM mode_weights";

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

    /** Builds one mode weight from the current row of the result. */
    private ModeWeight mapRow(ResultSet rs) throws SQLException {
        ModeWeight modeWeight = new ModeWeight();
        modeWeight.setMode(JdbcUtil.getEnum(rs, "mode", EngineMode.class));
        modeWeight.setSkillPct(JdbcUtil.getShort(rs, "skill_pct"));
        modeWeight.setFloorProximityPct(JdbcUtil.getShort(rs, "floor_proximity_pct"));
        modeWeight.setPendingWorkloadPct(JdbcUtil.getShort(rs, "pending_workload_pct"));
        modeWeight.setShiftBufferPct(JdbcUtil.getShort(rs, "shift_buffer_pct"));
        modeWeight.setRoomPriorityPct(JdbcUtil.getShort(rs, "room_priority_pct"));
        return modeWeight;
    }
}
