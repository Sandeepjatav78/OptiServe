package com.optiserve.engine.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.engine.entity.EngineMode;
import com.optiserve.engine.entity.EngineSetting;

import java.util.Optional;

/**
 * Database operations for the engine_settings table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface EngineSettingDao extends CrudDao<EngineSetting, Short> {

    /** Show active settings. */
    Optional<EngineSetting> getSettings();

    /** Change active mode. */
    boolean changeMode(EngineMode mode, Long updatedBy);
}
