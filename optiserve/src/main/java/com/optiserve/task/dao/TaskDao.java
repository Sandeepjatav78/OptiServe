package com.optiserve.task.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.common.enums.Priority;
import com.optiserve.task.entity.Task;

import java.util.List;
import java.util.Optional;

/** Database operations for the tasks table. */
public interface TaskDao extends CrudDao<Task, Long> {

    Optional<Task> findByTaskCode(String taskCode);

    List<Task> findByEmployee(Long employeeId);

    List<Task> findOpen();

    List<Task> findOverdue();

    boolean assignEmployee(Long taskId, Long employeeId);

    boolean markStarted(Long taskId);

    boolean markCompleted(Long taskId, String remarks);

    boolean updatePriority(Long taskId, Priority priority);
}
