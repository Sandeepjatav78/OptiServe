package com.optiserve.frontdesk.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.frontdesk.entity.Inspection;

import java.util.List;

/**
 * Database operations for the inspections table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface InspectionDao extends CrudDao<Inspection, Long> {

    /** Find by room. */
    List<Inspection> findByRoom(Integer roomNo);
}
