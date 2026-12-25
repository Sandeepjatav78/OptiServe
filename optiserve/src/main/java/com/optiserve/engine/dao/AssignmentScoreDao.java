package com.optiserve.engine.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.engine.entity.AssignmentScore;

/**
 * Database operations for the assignment_scores table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface AssignmentScoreDao extends CrudDao<AssignmentScore, Long> {
}
