package com.optiserve.controlroom.bo;

import com.optiserve.common.enums.Priority;
import com.optiserve.controlroom.entity.MaintenanceRequest;

/** Business rules of a maintenance request. */
public interface MaintenanceBO {

    /**
     * Saves the request, creates the repair task, assigns an employee and links the task to the request.
     * An Available room is marked Maintenance so that no guest is given a room that is being repaired.
     *
     * @param priority  null means: use the default priority of the repair type
     * @param readingId the energy reading that caused the request, or null
     * @throws com.optiserve.common.exception.BusinessRuleException if the room does not exist, the repair type is not a
     *         maintenance template, or the description is too short
     */
    MaintenanceRequest raise(Integer roomNo, Long templateId, Priority priority, String description, Long readingId, Long userId);
}
