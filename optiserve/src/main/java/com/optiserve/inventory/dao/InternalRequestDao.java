package com.optiserve.inventory.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.inventory.entity.InternalRequest;

import java.util.List;

/**
 * Database operations for the internal_requests table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface InternalRequestDao extends CrudDao<InternalRequest, Long> {

    /** Pending requests. */
    List<InternalRequest> findPending();

    /** Find by floor. */
    List<InternalRequest> findByFloor(Short floorNo);

    /** Accept request. */
    boolean accept(Long requestId, Integer qtyApproved, Long decidedBy);

    /** Reject request. */
    boolean reject(Long requestId, Long decidedBy);

    /** Link delivery task. */
    boolean linkDeliveryTask(Long requestId, Long taskId);
}
