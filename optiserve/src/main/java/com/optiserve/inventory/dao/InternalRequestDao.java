package com.optiserve.inventory.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.inventory.entity.InternalRequest;

import java.util.List;

/** Database operations for the internal_requests table. */
public interface InternalRequestDao extends CrudDao<InternalRequest, Long> {

    List<InternalRequest> findPending();

    List<InternalRequest> findByFloor(Short floorNo);

    boolean accept(Long requestId, Integer qtyApproved, Long decidedBy);

    boolean reject(Long requestId, Long decidedBy);

    boolean linkDeliveryTask(Long requestId, Long taskId);
}
