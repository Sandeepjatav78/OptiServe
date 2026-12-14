package com.optiserve.controlroom.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.controlroom.entity.MaintenanceRequest;

import java.util.List;

/** Database operations for the maintenance_requests table. */
public interface MaintenanceRequestDao extends CrudDao<MaintenanceRequest, Long> {

    List<MaintenanceRequest> findByRoom(Integer roomNo);

    boolean linkTask(Long requestId, Long taskId);
}
