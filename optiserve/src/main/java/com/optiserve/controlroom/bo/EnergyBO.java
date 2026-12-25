package com.optiserve.controlroom.bo;

import com.optiserve.controlroom.entity.EnergyReading;
import com.optiserve.controlroom.entity.MaintenanceRequest;

/** Business rules of the energy monitoring. */
public interface EnergyBO {

    /** What happened after a reading was saved. maintenanceRequest is null when the room is within its limit. */
    record Result(EnergyReading reading, MaintenanceRequest maintenanceRequest) {
    }

    /**
     * Saves a daily reading. A reading above its limit raises a maintenance request (Electrical Repair)
     * for the room, with a task for an employee.
     *
     * @throws com.optiserve.common.exception.BusinessRuleException if the room is unknown, a number is not valid,
     *         the date is in the future, or the room already has a reading for that date
     */
    Result record(EnergyReading reading, Long userId);
}
