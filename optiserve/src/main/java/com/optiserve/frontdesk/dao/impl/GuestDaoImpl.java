package com.optiserve.frontdesk.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.frontdesk.dao.GuestDao;
import com.optiserve.frontdesk.entity.Guest;
import com.optiserve.frontdesk.entity.ProofType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the guests table with plain JDBC. */
public class GuestDaoImpl implements GuestDao {
    private final ConnectionProvider connections;

    public GuestDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Guest insert(Guest guest) {
        String sql = "INSERT INTO guests (full_name, mobile, proof_type, id_number) "
                + "VALUES (?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, guest.getFullName());
            ps.setString(2, guest.getMobile());
            ps.setString(3, JdbcUtil.name(guest.getProofType()));
            ps.setString(4, guest.getIdNumber());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Guest> findById(Long guestId) {
        String sql = "SELECT * FROM guests "
                + "WHERE guest_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, guestId);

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

    public List<Guest> findAll() {
        String sql = "SELECT * FROM guests "
                + "ORDER BY guest_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Guest> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Guest guest) {
        String sql = "UPDATE guests "
                + "SET full_name = ?, mobile = ?, proof_type = ?, id_number = ? "
                + "WHERE guest_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, guest.getFullName());
            ps.setString(2, guest.getMobile());
            ps.setString(3, JdbcUtil.name(guest.getProofType()));
            ps.setString(4, guest.getIdNumber());
            ps.setObject(5, guest.getGuestId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long guestId) {
        String sql = "DELETE FROM guests "
                + "WHERE guest_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, guestId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM guests";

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

    public Optional<Guest> findByMobile(String mobile) {
        String sql = "SELECT * FROM guests "
                + "WHERE mobile = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, mobile);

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

    /** Builds one guest from the current row of the result. */
    private Guest mapRow(ResultSet rs) throws SQLException {
        Guest guest = new Guest();
        guest.setGuestId(rs.getObject("guest_id", Long.class));
        guest.setFullName(rs.getString("full_name"));
        guest.setMobile(rs.getString("mobile"));
        guest.setProofType(JdbcUtil.getEnum(rs, "proof_type", ProofType.class));
        guest.setIdNumber(rs.getString("id_number"));
        return guest;
    }
}
