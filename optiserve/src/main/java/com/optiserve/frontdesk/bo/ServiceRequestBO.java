package com.optiserve.frontdesk.bo;

import com.optiserve.common.enums.Priority;
import com.optiserve.frontdesk.entity.ServiceRequest;

/** Business rules of a guest service request. */
public interface ServiceRequestBO {

    /**
     * Saves the request, creates the task that does the work, assigns an employee and links the task to the request.
     *
     * @param priority null means: use the default priority of the request type
     * @throws com.optiserve.common.exception.BusinessRuleException if the booking is not checked in,
     *         the request type is not a guest service or housekeeping template, or the description is too short
     */
    ServiceRequest create(Long bookingId, Long templateId, Priority priority, String description, Long userId);
}
