package com.optiserve.frontdesk.bo;

import com.optiserve.frontdesk.entity.Booking;
import com.optiserve.task.entity.Task;

/** Business rules of check-in and check-out. */
public interface BookingBO {

    /**
     * Checks a guest into a room: creates the booking and marks the room Occupied.
     *
     * @throws com.optiserve.common.exception.BusinessRuleException if the guest or room is unknown,
     *         the room is not Available, or the number of nights is not between 1 and 30
     */
    Booking checkIn(Long guestId, Integer roomNo, Short nights, Long userId);

    /**
     * Checks the guest out: closes the booking, marks the room Cleaning and creates the cleaning task.
     * The guest can only leave when the room is vacated, the payment is done and the keys are returned.
     *
     * @return the cleaning task (it is assigned to an employee if one fits)
     * @throws com.optiserve.common.exception.BusinessRuleException if the booking is unknown, already closed, or a checkout step is missing
     */
    Task checkOut(Long bookingId, boolean roomVacated, boolean paymentCompleted, boolean keysReturned, Long userId);
}
