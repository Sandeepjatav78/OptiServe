package com.optiserve.task.dao;

import com.optiserve.task.entity.TemplateSkill;

import java.util.List;
import java.util.Optional;

/** Database operations for the template_skills table. */
public interface TemplateSkillDao {

    /** Adds a row and returns it as saved. */
    TemplateSkill insert(TemplateSkill row);

    /** One row by its two key columns. */
    Optional<TemplateSkill> findById(Long templateId, Long skillId);

    /** All rows. */
    List<TemplateSkill> findAll();

    /** Replaces one skill_id with another. True if a row was changed. */
    boolean update(Long templateId, Long oldSkillId, Long newSkillId);

    /** Removes a row. True if it was removed. */
    boolean deleteById(Long templateId, Long skillId);

    /** Number of rows. */
    long count();

    List<TemplateSkill> findByTemplate(Long templateId);
}
