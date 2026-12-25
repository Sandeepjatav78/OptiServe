package com.optiserve.task.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;

import java.util.List;

/**
 * Database operations for the task_templates table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface TaskTemplateDao extends CrudDao<TaskTemplate, Long> {

    /** Find by category. */
    List<TaskTemplate> findByCategory(TemplateCategory category);
}
