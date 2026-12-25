package com.optiserve.task.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.task.entity.TaskHistory;

import java.util.List;

/**
 * Database operations for the task_history table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface TaskHistoryDao extends CrudDao<TaskHistory, Long> {

    /** Find by task. */
    List<TaskHistory> findByTask(Long taskId);
}
