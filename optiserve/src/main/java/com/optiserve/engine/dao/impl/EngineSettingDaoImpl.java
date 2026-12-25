package com.optiserve.engine.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.engine.dao.EngineSettingDao;
import com.optiserve.engine.entity.EngineMode;
import com.optiserve.engine.entity.EngineSetting;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the engine_settings table with plain JDBC. */
public class EngineSettingDaoImpl implements EngineSettingDao {
    private final ConnectionProvider connections;

    public EngineSettingDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public EngineSetting insert(EngineSetting engineSetting) {
        String sql = "INSERT INTO engine_settings (settings_id, active_mode, updated_by) "
                + "VALUES (?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, engineSetting.getSettingsId());
            ps.setString(2, JdbcUtil.name(engineSetting.getActiveMode()));
            ps.setObject(3, engineSetting.getUpdatedBy());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<EngineSetting> findById(Short settingsId) {
        String sql = "SELECT * FROM engine_settings "
                + "WHERE settings_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, settingsId);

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

    public List<EngineSetting> findAll() {
        String sql = "SELECT * FROM engine_settings "
                + "ORDER BY settings_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<EngineSetting> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(EngineSetting engineSetting) {
        String sql = "UPDATE engine_settings "
                + "SET active_mode = ?, updated_by = ?, updated_at = now() "
                + "WHERE settings_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, JdbcUtil.name(engineSetting.getActiveMode()));
            ps.setObject(2, engineSetting.getUpdatedBy());
            ps.setObject(3, engineSetting.getSettingsId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Short settingsId) {
        String sql = "DELETE FROM engine_settings "
                + "WHERE settings_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, settingsId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM engine_settings";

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

    public Optional<EngineSetting> getSettings() {
        String sql = "SELECT * FROM engine_settings "
                + "WHERE settings_id = 1";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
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

    public boolean changeMode(EngineMode mode, Long updatedBy) {
        String sql = "UPDATE engine_settings "
                + "SET active_mode = ?, updated_by = ?, updated_at = now() "
                + "WHERE settings_id = 1";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, JdbcUtil.name(mode));
            ps.setObject(2, updatedBy);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one engine setting from the current row of the result. */
    private EngineSetting mapRow(ResultSet rs) throws SQLException {
        EngineSetting engineSetting = new EngineSetting();
        engineSetting.setSettingsId(JdbcUtil.getShort(rs, "settings_id"));
        engineSetting.setActiveMode(JdbcUtil.getEnum(rs, "active_mode", EngineMode.class));
        engineSetting.setUpdatedBy(rs.getObject("updated_by", Long.class));
        engineSetting.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        return engineSetting;
    }
}
