package com.optiserve.task.dao;

import com.optiserve.task.entity.TemplateSkill;

import java.util.List;
import java.util.Optional;

/** Database operations for the template_skills table. */
public interface TemplateSkillDao {

    /** Adds a new template skill and returns it as saved in the database. */
    TemplateSkill insert(TemplateSkill templateSkill);

    /** Finds one template skill by its two key values. Returns empty if there is none. */
    Optional<TemplateSkill> findById(Long templateId, Long skillId);

    /** Returns all rows of the table. */
    List<TemplateSkill> findAll();

    /** Replaces one skill_id with another for the same template_id. Returns true if a row was changed. */
    boolean update(Long templateId, Long oldSkillId, Long newSkillId);

    /** Deletes one template skill. Returns true if a row was deleted. */
    boolean deleteById(Long templateId, Long skillId);

    /** Returns how many rows the table has. */
    long count();

    /** Find by template. */
    List<TemplateSkill> findByTemplate(Long templateId);
}
