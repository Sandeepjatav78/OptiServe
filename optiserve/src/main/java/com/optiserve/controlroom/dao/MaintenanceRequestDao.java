package com.optiserve.controlroom.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.controlroom.entity.MaintenanceRequest;

import java.util.List;

/**
 * Database operations for the maintenance_requests table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface MaintenanceRequestDao extends CrudDao<MaintenanceRequest, Long> {

    /** Find by room. */
    List<MaintenanceRequest> findByRoom(Integer roomNo);

    /** Link task. */
    boolean linkTask(Long requestId, Long taskId);
}
