package com.optiserve.frontdesk.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.frontdesk.entity.Booking;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Database operations for the bookings table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface BookingDao extends CrudDao<Booking, Long> {

    /** Find by booking code. */
    Optional<Booking> findByBookingCode(String bookingCode);

    /** Open bookings. */
    List<Booking> findOpen();

    /** Open booking of a room. */
    Optional<Booking> findOpenByRoom(Integer roomNo);

    /** Check out. */
    boolean checkOut(Long bookingId, LocalDate checkoutDate, Boolean roomVacated, Boolean paymentCompleted, Boolean keysReturned, Long checkedOutBy);
}
