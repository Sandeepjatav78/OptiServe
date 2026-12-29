package com.optiserve.task.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.common.enums.Priority;
import com.optiserve.task.entity.Task;

import java.util.List;
import java.util.Optional;

/**
 * Database operations for the tasks table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface TaskDao extends CrudDao<Task, Long> {

    /** Find by task code. */
    Optional<Task> findByTaskCode(String taskCode);

    /** Find by employee. */
    List<Task> findByEmployee(Long employeeId);

    /** Open tasks. */
    List<Task> findOpen();

    /** Overdue tasks. */
    List<Task> findOverdue();

    /** Assign employee. */
    boolean assignEmployee(Long taskId, Long employeeId);

    /** Takes the employee off an open task and clears its start time (used by an escalation). */
    boolean unassign(Long taskId);

    /** Start task. */
    boolean markStarted(Long taskId);

    /** Complete task. */
    boolean markCompleted(Long taskId, String remarks);

    /** Change priority. */
    boolean updatePriority(Long taskId, Priority priority);
}
