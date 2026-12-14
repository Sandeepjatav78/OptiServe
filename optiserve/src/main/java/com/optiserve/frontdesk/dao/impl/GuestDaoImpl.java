package com.optiserve.frontdesk.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.frontdesk.dao.GuestDao;
import com.optiserve.frontdesk.entity.Guest;
import com.optiserve.frontdesk.entity.ProofType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** JDBC code for the guests table. */
public class GuestDaoImpl implements GuestDao {

    private static final String SELECT = "SELECT * FROM guests";

    private final JdbcHelper jdbc;

    public GuestDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Guest insert(Guest row) {
        String sql = "INSERT INTO guests (full_name, mobile, proof_type, id_number) "
                + "VALUES (?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getFullName(), row.getMobile(), row.getProofType(), row.getIdNumber());
    }

    public Optional<Guest> findById(Long guestId) {
        return jdbc.queryOne(SELECT + " WHERE guest_id = ?", this::mapRow, guestId);
    }

    public List<Guest> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY guest_id", this::mapRow);
    }

    public boolean update(Guest row) {
        String sql = "UPDATE guests SET full_name = ?, mobile = ?, proof_type = ?, id_number = ? "
                + "WHERE guest_id = ?";
        return jdbc.update(sql, row.getFullName(), row.getMobile(), row.getProofType(), row.getIdNumber(), row.getGuestId()) > 0;
    }

    public boolean deleteById(Long guestId) {
        return jdbc.update("DELETE FROM guests WHERE guest_id = ?", guestId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM guests");
    }

    public Optional<Guest> findByMobile(String mobile) {
        return jdbc.queryOne(SELECT + " WHERE mobile = ?", this::mapRow, mobile);
    }

    /** Turns the current database row into an object. */
    private Guest mapRow(ResultSet rs) throws SQLException {
        Guest row = new Guest();
        row.setGuestId(rs.getObject("guest_id", Long.class));
        row.setFullName(rs.getString("full_name"));
        row.setMobile(rs.getString("mobile"));
        row.setProofType(JdbcHelper.getEnum(rs, "proof_type", ProofType.class));
        row.setIdNumber(rs.getString("id_number"));
        return row;
    }
}
