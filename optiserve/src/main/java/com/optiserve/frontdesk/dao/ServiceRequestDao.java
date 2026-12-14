package com.optiserve.frontdesk.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.frontdesk.entity.ServiceRequest;

import java.util.List;

/** Database operations for the service_requests table. */
public interface ServiceRequestDao extends CrudDao<ServiceRequest, Long> {

    List<ServiceRequest> findByBooking(Long bookingId);

    boolean linkTask(Long requestId, Long taskId);
}
