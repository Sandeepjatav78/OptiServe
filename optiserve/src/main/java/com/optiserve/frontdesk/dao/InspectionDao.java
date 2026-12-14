package com.optiserve.frontdesk.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.frontdesk.entity.Inspection;

import java.util.List;

/** Database operations for the inspections table. */
public interface InspectionDao extends CrudDao<Inspection, Long> {

    List<Inspection> findByRoom(Integer roomNo);
}
