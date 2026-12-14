package com.optiserve.engine.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.engine.dao.EngineSettingDao;
import com.optiserve.engine.entity.EngineMode;
import com.optiserve.engine.entity.EngineSetting;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the engine_settings table. */
public class EngineSettingDaoImpl implements EngineSettingDao {

    private static final String SELECT = "SELECT * FROM engine_settings";

    private final JdbcHelper jdbc;

    public EngineSettingDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public EngineSetting insert(EngineSetting row) {
        String sql = "INSERT INTO engine_settings (settings_id, active_mode, updated_by) "
                + "VALUES (?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getSettingsId(), row.getActiveMode(), row.getUpdatedBy());
    }

    public Optional<EngineSetting> findById(Short settingsId) {
        return jdbc.queryOne(SELECT + " WHERE settings_id = ?", this::mapRow, settingsId);
    }

    public List<EngineSetting> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY settings_id", this::mapRow);
    }

    public boolean update(EngineSetting row) {
        String sql = "UPDATE engine_settings SET active_mode = ?, updated_by = ?, updated_at = now() "
                + "WHERE settings_id = ?";
        return jdbc.update(sql, row.getActiveMode(), row.getUpdatedBy(), row.getSettingsId()) > 0;
    }

    public boolean deleteById(Short settingsId) {
        return jdbc.update("DELETE FROM engine_settings WHERE settings_id = ?", settingsId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM engine_settings");
    }

    public Optional<EngineSetting> getSettings() {
        return jdbc.queryOne(SELECT + " WHERE settings_id = 1", this::mapRow);
    }

    public boolean changeMode(EngineMode mode, Long updatedBy) {
        String sql = "UPDATE engine_settings SET active_mode = ?, updated_by = ?, updated_at = now() "
                + "WHERE settings_id = 1";
        return jdbc.update(sql, mode, updatedBy) > 0;
    }

    /** Turns the current database row into an object. */
    private EngineSetting mapRow(ResultSet rs) throws SQLException {
        EngineSetting row = new EngineSetting();
        row.setSettingsId(JdbcHelper.getShort(rs, "settings_id"));
        row.setActiveMode(JdbcHelper.getEnum(rs, "active_mode", EngineMode.class));
        row.setUpdatedBy(rs.getObject("updated_by", Long.class));
        row.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        return row;
    }
}
