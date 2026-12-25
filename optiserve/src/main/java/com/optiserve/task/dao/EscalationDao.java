package com.optiserve.task.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.task.entity.Escalation;

import java.util.List;

/**
 * Database operations for the escalations table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface EscalationDao extends CrudDao<Escalation, Long> {

    /** Find by task. */
    List<Escalation> findByTask(Long taskId);
}
