package com.optiserve.inventory.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.inventory.dao.VendorDao;
import com.optiserve.inventory.entity.Sector;
import com.optiserve.inventory.entity.Vendor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** JDBC code for the vendors table. */
public class VendorDaoImpl implements VendorDao {

    private static final String SELECT = "SELECT * FROM vendors";

    private final JdbcHelper jdbc;

    public VendorDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Vendor insert(Vendor row) {
        String sql = "INSERT INTO vendors (name, sector, contact_person, phone, lead_days) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getName(), row.getSector(), row.getContactPerson(), row.getPhone(), row.getLeadDays());
    }

    public Optional<Vendor> findById(Long vendorId) {
        return jdbc.queryOne(SELECT + " WHERE vendor_id = ?", this::mapRow, vendorId);
    }

    public List<Vendor> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY vendor_id", this::mapRow);
    }

    public boolean update(Vendor row) {
        String sql = "UPDATE vendors SET name = ?, sector = ?, contact_person = ?, phone = ?, lead_days = ? "
                + "WHERE vendor_id = ?";
        return jdbc.update(sql, row.getName(), row.getSector(), row.getContactPerson(), row.getPhone(), row.getLeadDays(), row.getVendorId()) > 0;
    }

    public boolean deleteById(Long vendorId) {
        return jdbc.update("DELETE FROM vendors WHERE vendor_id = ?", vendorId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM vendors");
    }

    public List<Vendor> findBySector(Sector sector) {
        return jdbc.queryList(SELECT + " WHERE sector = ? ORDER BY vendor_id", this::mapRow, sector);
    }

    /** Turns the current database row into an object. */
    private Vendor mapRow(ResultSet rs) throws SQLException {
        Vendor row = new Vendor();
        row.setVendorId(rs.getObject("vendor_id", Long.class));
        row.setName(rs.getString("name"));
        row.setSector(JdbcHelper.getEnum(rs, "sector", Sector.class));
        row.setContactPerson(rs.getString("contact_person"));
        row.setPhone(rs.getString("phone"));
        row.setLeadDays(JdbcHelper.getShort(rs, "lead_days"));
        return row;
    }
}
