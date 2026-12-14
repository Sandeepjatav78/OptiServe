package com.optiserve.task.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;

import java.util.List;

/** Database operations for the task_templates table. */
public interface TaskTemplateDao extends CrudDao<TaskTemplate, Long> {

    List<TaskTemplate> findByCategory(TemplateCategory category);
}
