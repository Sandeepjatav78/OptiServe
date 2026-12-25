package com.optiserve.frontdesk.bo;

import com.optiserve.frontdesk.entity.Inspection;

/** Business rules of a room inspection. */
public interface InspectionBO {

    /**
     * Saves the inspection and decides the next room status:
     * a maintenance issue sends the room to Maintenance, otherwise it is Available again.
     *
     * @throws com.optiserve.common.exception.BusinessRuleException if the room does not exist or does not wait for an inspection
     */
    Inspection record(Inspection inspection, Long userId);
}
