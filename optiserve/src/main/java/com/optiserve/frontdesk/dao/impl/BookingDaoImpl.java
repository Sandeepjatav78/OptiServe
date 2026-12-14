package com.optiserve.frontdesk.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.frontdesk.dao.BookingDao;
import com.optiserve.frontdesk.entity.Booking;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** JDBC code for the bookings table. */
public class BookingDaoImpl implements BookingDao {

    private static final String SELECT = "SELECT * FROM bookings";

    private final JdbcHelper jdbc;

    public BookingDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Booking insert(Booking row) {
        String sql = "INSERT INTO bookings (guest_id, room_no, check_in_date, nights, checked_in_by) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getGuestId(), row.getRoomNo(), row.getCheckInDate(), row.getNights(), row.getCheckedInBy());
    }

    public Optional<Booking> findById(Long bookingId) {
        return jdbc.queryOne(SELECT + " WHERE booking_id = ?", this::mapRow, bookingId);
    }

    public List<Booking> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY booking_id", this::mapRow);
    }

    public boolean update(Booking row) {
        String sql = "UPDATE bookings SET guest_id = ?, room_no = ?, check_in_date = ?, nights = ?, checkout_date = ?, room_vacated = ?, payment_completed = ?, keys_returned = ?, checked_in_by = ?, checked_out_by = ? "
                + "WHERE booking_id = ?";
        return jdbc.update(sql, row.getGuestId(), row.getRoomNo(), row.getCheckInDate(), row.getNights(), row.getCheckoutDate(), row.getRoomVacated(), row.getPaymentCompleted(), row.getKeysReturned(), row.getCheckedInBy(), row.getCheckedOutBy(), row.getBookingId()) > 0;
    }

    public boolean deleteById(Long bookingId) {
        return jdbc.update("DELETE FROM bookings WHERE booking_id = ?", bookingId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM bookings");
    }

    public Optional<Booking> findByBookingCode(String bookingCode) {
        return jdbc.queryOne(SELECT + " WHERE booking_code = ?", this::mapRow, bookingCode);
    }

    public List<Booking> findOpen() {
        return jdbc.queryList(SELECT + " WHERE checkout_date IS NULL ORDER BY booking_id", this::mapRow);
    }

    public Optional<Booking> findOpenByRoom(Integer roomNo) {
        return jdbc.queryOne(SELECT + " WHERE room_no = ? AND checkout_date IS NULL", this::mapRow, roomNo);
    }

    public boolean checkOut(Long bookingId, LocalDate checkoutDate, Boolean roomVacated, Boolean paymentCompleted, Boolean keysReturned, Long checkedOutBy) {
        String sql = "UPDATE bookings SET checkout_date = ?, room_vacated = ?, payment_completed = ?, keys_returned = ?, checked_out_by = ? "
                + "WHERE booking_id = ? AND checkout_date IS NULL";
        return jdbc.update(sql, checkoutDate, roomVacated, paymentCompleted, keysReturned, checkedOutBy, bookingId) > 0;
    }

    /** Turns the current database row into an object. */
    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking row = new Booking();
        row.setBookingId(rs.getObject("booking_id", Long.class));
        row.setBookingCode(rs.getString("booking_code"));
        row.setGuestId(rs.getObject("guest_id", Long.class));
        row.setRoomNo(rs.getObject("room_no", Integer.class));
        row.setCheckInDate(rs.getObject("check_in_date", LocalDate.class));
        row.setNights(JdbcHelper.getShort(rs, "nights"));
        row.setCheckoutDate(rs.getObject("checkout_date", LocalDate.class));
        row.setRoomVacated(rs.getObject("room_vacated", Boolean.class));
        row.setPaymentCompleted(rs.getObject("payment_completed", Boolean.class));
        row.setKeysReturned(rs.getObject("keys_returned", Boolean.class));
        row.setCheckedInBy(rs.getObject("checked_in_by", Long.class));
        row.setCheckedOutBy(rs.getObject("checked_out_by", Long.class));
        return row;
    }
}
