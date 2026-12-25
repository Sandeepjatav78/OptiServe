package com.optiserve.frontdesk.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.frontdesk.dao.BookingDao;
import com.optiserve.frontdesk.entity.Booking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the bookings table with plain JDBC. */
public class BookingDaoImpl implements BookingDao {
    private final ConnectionProvider connections;

    public BookingDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Booking insert(Booking booking) {
        String sql = "INSERT INTO bookings (guest_id, room_no, check_in_date, nights, checked_in_by) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, booking.getGuestId());
            ps.setObject(2, booking.getRoomNo());
            ps.setObject(3, booking.getCheckInDate());
            ps.setObject(4, booking.getNights());
            ps.setObject(5, booking.getCheckedInBy());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Booking> findById(Long bookingId) {
        String sql = "SELECT * FROM bookings "
                + "WHERE booking_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, bookingId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Booking> findAll() {
        String sql = "SELECT * FROM bookings "
                + "ORDER BY booking_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Booking> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Booking booking) {
        String sql = "UPDATE bookings "
                + "SET guest_id = ?, room_no = ?, check_in_date = ?, nights = ?, checkout_date = ?, room_vacated = ?, payment_completed = ?, keys_returned = ?, checked_in_by = ?, checked_out_by = ? "
                + "WHERE booking_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, booking.getGuestId());
            ps.setObject(2, booking.getRoomNo());
            ps.setObject(3, booking.getCheckInDate());
            ps.setObject(4, booking.getNights());
            ps.setObject(5, booking.getCheckoutDate());
            ps.setObject(6, booking.getRoomVacated());
            ps.setObject(7, booking.getPaymentCompleted());
            ps.setObject(8, booking.getKeysReturned());
            ps.setObject(9, booking.getCheckedInBy());
            ps.setObject(10, booking.getCheckedOutBy());
            ps.setObject(11, booking.getBookingId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long bookingId) {
        String sql = "DELETE FROM bookings "
                + "WHERE booking_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, bookingId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM bookings";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Booking> findByBookingCode(String bookingCode) {
        String sql = "SELECT * FROM bookings "
                + "WHERE booking_code = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bookingCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Booking> findOpen() {
        String sql = "SELECT * FROM bookings "
                + "WHERE checkout_date IS NULL "
                + "ORDER BY booking_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Booking> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Booking> findOpenByRoom(Integer roomNo) {
        String sql = "SELECT * FROM bookings "
                + "WHERE room_no = ? AND checkout_date IS NULL";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, roomNo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean checkOut(Long bookingId, LocalDate checkoutDate, Boolean roomVacated, Boolean paymentCompleted, Boolean keysReturned, Long checkedOutBy) {
        String sql = "UPDATE bookings "
                + "SET checkout_date = ?, room_vacated = ?, payment_completed = ?, keys_returned = ?, checked_out_by = ? "
                + "WHERE booking_id = ? AND checkout_date IS NULL";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, checkoutDate);
            ps.setObject(2, roomVacated);
            ps.setObject(3, paymentCompleted);
            ps.setObject(4, keysReturned);
            ps.setObject(5, checkedOutBy);
            ps.setObject(6, bookingId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one booking from the current row of the result. */
    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getObject("booking_id", Long.class));
        booking.setBookingCode(rs.getString("booking_code"));
        booking.setGuestId(rs.getObject("guest_id", Long.class));
        booking.setRoomNo(rs.getObject("room_no", Integer.class));
        booking.setCheckInDate(rs.getObject("check_in_date", LocalDate.class));
        booking.setNights(JdbcUtil.getShort(rs, "nights"));
        booking.setCheckoutDate(rs.getObject("checkout_date", LocalDate.class));
        booking.setRoomVacated(rs.getObject("room_vacated", Boolean.class));
        booking.setPaymentCompleted(rs.getObject("payment_completed", Boolean.class));
        booking.setKeysReturned(rs.getObject("keys_returned", Boolean.class));
        booking.setCheckedInBy(rs.getObject("checked_in_by", Long.class));
        booking.setCheckedOutBy(rs.getObject("checked_out_by", Long.class));
        return booking;
    }
}
