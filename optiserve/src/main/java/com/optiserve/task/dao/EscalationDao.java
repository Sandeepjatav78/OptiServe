package com.optiserve.task.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.task.entity.Escalation;

import java.util.List;

/** Database operations for the escalations table. */
public interface EscalationDao extends CrudDao<Escalation, Long> {

    List<Escalation> findByTask(Long taskId);
}
