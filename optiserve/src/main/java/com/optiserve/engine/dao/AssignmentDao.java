package com.optiserve.engine.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.engine.entity.Assignment;

import java.util.List;

/**
 * Database operations for the assignments table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface AssignmentDao extends CrudDao<Assignment, Long> {

    /** Find by task. */
    List<Assignment> findByTask(Long taskId);

    /** Find by employee. */
    List<Assignment> findByEmployee(Long employeeId);
}
