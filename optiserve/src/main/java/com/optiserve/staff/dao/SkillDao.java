package com.optiserve.staff.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.staff.entity.Skill;

import java.util.Optional;

/**
 * Database operations for the skills table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface SkillDao extends CrudDao<Skill, Long> {

    /** Find by name. */
    Optional<Skill> findByName(String name);
}
