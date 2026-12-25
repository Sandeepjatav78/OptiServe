package com.optiserve.staff.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.staff.entity.Shift;

import java.util.Optional;

/**
 * Database operations for the shifts table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface ShiftDao extends CrudDao<Shift, Long> {

    /** Find by name. */
    Optional<Shift> findByName(String name);
}
