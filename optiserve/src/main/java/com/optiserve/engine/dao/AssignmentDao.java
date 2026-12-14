package com.optiserve.engine.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.engine.entity.Assignment;

import java.util.List;

/** Database operations for the assignments table. */
public interface AssignmentDao extends CrudDao<Assignment, Long> {

    List<Assignment> findByTask(Long taskId);

    List<Assignment> findByEmployee(Long employeeId);
}
