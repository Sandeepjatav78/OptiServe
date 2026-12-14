package com.optiserve.staff.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.staff.entity.Shift;

import java.util.Optional;

/** Database operations for the shifts table. */
public interface ShiftDao extends CrudDao<Shift, Long> {

    Optional<Shift> findByName(String name);
}
