package com.optiserve.task.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.task.entity.TaskHistory;

import java.util.List;

/** Database operations for the task_history table. */
public interface TaskHistoryDao extends CrudDao<TaskHistory, Long> {

    List<TaskHistory> findByTask(Long taskId);
}
