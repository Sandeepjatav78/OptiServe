package com.optiserve.frontdesk.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.frontdesk.entity.ServiceRequest;

import java.util.List;

/**
 * Database operations for the service_requests table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface ServiceRequestDao extends CrudDao<ServiceRequest, Long> {

    /** Find by booking. */
    List<ServiceRequest> findByBooking(Long bookingId);

    /** Link task. */
    boolean linkTask(Long requestId, Long taskId);
}
