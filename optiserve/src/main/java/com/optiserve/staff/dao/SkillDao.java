package com.optiserve.staff.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.staff.entity.Skill;

import java.util.Optional;

/** Database operations for the skills table. */
public interface SkillDao extends CrudDao<Skill, Long> {

    Optional<Skill> findByName(String name);
}
