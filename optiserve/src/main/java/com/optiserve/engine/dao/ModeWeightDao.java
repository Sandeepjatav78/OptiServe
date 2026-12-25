package com.optiserve.engine.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.engine.entity.EngineMode;
import com.optiserve.engine.entity.ModeWeight;

/**
 * Database operations for the mode_weights table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface ModeWeightDao extends CrudDao<ModeWeight, EngineMode> {
}
