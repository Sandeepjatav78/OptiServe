package com.optiserve.engine.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.engine.dao.ModeWeightDao;
import com.optiserve.engine.entity.EngineMode;
import com.optiserve.engine.entity.ModeWeight;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** JDBC code for the mode_weights table. */
public class ModeWeightDaoImpl implements ModeWeightDao {

    private static final String SELECT = "SELECT * FROM mode_weights";

    private final JdbcHelper jdbc;

    public ModeWeightDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public ModeWeight insert(ModeWeight row) {
        String sql = "INSERT INTO mode_weights (mode, skill_pct, floor_proximity_pct, pending_workload_pct, shift_buffer_pct, room_priority_pct) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getMode(), row.getSkillPct(), row.getFloorProximityPct(), row.getPendingWorkloadPct(), row.getShiftBufferPct(), row.getRoomPriorityPct());
    }

    public Optional<ModeWeight> findById(EngineMode mode) {
        return jdbc.queryOne(SELECT + " WHERE mode = ?", this::mapRow, mode);
    }

    public List<ModeWeight> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY mode", this::mapRow);
    }

    public boolean update(ModeWeight row) {
        String sql = "UPDATE mode_weights SET skill_pct = ?, floor_proximity_pct = ?, pending_workload_pct = ?, shift_buffer_pct = ?, room_priority_pct = ? "
                + "WHERE mode = ?";
        return jdbc.update(sql, row.getSkillPct(), row.getFloorProximityPct(), row.getPendingWorkloadPct(), row.getShiftBufferPct(), row.getRoomPriorityPct(), row.getMode()) > 0;
    }

    public boolean deleteById(EngineMode mode) {
        return jdbc.update("DELETE FROM mode_weights WHERE mode = ?", mode) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM mode_weights");
    }

    /** Turns the current database row into an object. */
    private ModeWeight mapRow(ResultSet rs) throws SQLException {
        ModeWeight row = new ModeWeight();
        row.setMode(JdbcHelper.getEnum(rs, "mode", EngineMode.class));
        row.setSkillPct(JdbcHelper.getShort(rs, "skill_pct"));
        row.setFloorProximityPct(JdbcHelper.getShort(rs, "floor_proximity_pct"));
        row.setPendingWorkloadPct(JdbcHelper.getShort(rs, "pending_workload_pct"));
        row.setShiftBufferPct(JdbcHelper.getShort(rs, "shift_buffer_pct"));
        row.setRoomPriorityPct(JdbcHelper.getShort(rs, "room_priority_pct"));
        return row;
    }
}
