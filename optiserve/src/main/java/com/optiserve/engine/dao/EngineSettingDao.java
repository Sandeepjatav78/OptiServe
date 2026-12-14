package com.optiserve.engine.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.engine.entity.EngineMode;
import com.optiserve.engine.entity.EngineSetting;

import java.util.Optional;

/** Database operations for the engine_settings table. */
public interface EngineSettingDao extends CrudDao<EngineSetting, Short> {

    Optional<EngineSetting> getSettings();

    boolean changeMode(EngineMode mode, Long updatedBy);
}
