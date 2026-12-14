package com.optiserve.frontdesk.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.frontdesk.entity.Booking;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Database operations for the bookings table. */
public interface BookingDao extends CrudDao<Booking, Long> {

    Optional<Booking> findByBookingCode(String bookingCode);

    List<Booking> findOpen();

    Optional<Booking> findOpenByRoom(Integer roomNo);

    boolean checkOut(Long bookingId, LocalDate checkoutDate, Boolean roomVacated, Boolean paymentCompleted, Boolean keysReturned, Long checkedOutBy);
}
