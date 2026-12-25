package com.optiserve.inventory.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.inventory.dao.VendorDao;
import com.optiserve.inventory.entity.Sector;
import com.optiserve.inventory.entity.Vendor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the vendors table with plain JDBC. */
public class VendorDaoImpl implements VendorDao {
    private final ConnectionProvider connections;

    public VendorDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Vendor insert(Vendor vendor) {
        String sql = "INSERT INTO vendors (name, sector, contact_person, phone, lead_days) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, vendor.getName());
            ps.setString(2, JdbcUtil.name(vendor.getSector()));
            ps.setString(3, vendor.getContactPerson());
            ps.setString(4, vendor.getPhone());
            ps.setObject(5, vendor.getLeadDays());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Vendor> findById(Long vendorId) {
        String sql = "SELECT * FROM vendors "
                + "WHERE vendor_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, vendorId);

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

    public List<Vendor> findAll() {
        String sql = "SELECT * FROM vendors "
                + "ORDER BY vendor_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Vendor> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Vendor vendor) {
        String sql = "UPDATE vendors "
                + "SET name = ?, sector = ?, contact_person = ?, phone = ?, lead_days = ? "
                + "WHERE vendor_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, vendor.getName());
            ps.setString(2, JdbcUtil.name(vendor.getSector()));
            ps.setString(3, vendor.getContactPerson());
            ps.setString(4, vendor.getPhone());
            ps.setObject(5, vendor.getLeadDays());
            ps.setObject(6, vendor.getVendorId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long vendorId) {
        String sql = "DELETE FROM vendors "
                + "WHERE vendor_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, vendorId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM vendors";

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

    public List<Vendor> findBySector(Sector sector) {
        String sql = "SELECT * FROM vendors "
                + "WHERE sector = ? "
                + "ORDER BY vendor_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, JdbcUtil.name(sector));

            try (ResultSet rs = ps.executeQuery()) {
                List<Vendor> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one vendor from the current row of the result. */
    private Vendor mapRow(ResultSet rs) throws SQLException {
        Vendor vendor = new Vendor();
        vendor.setVendorId(rs.getObject("vendor_id", Long.class));
        vendor.setName(rs.getString("name"));
        vendor.setSector(JdbcUtil.getEnum(rs, "sector", Sector.class));
        vendor.setContactPerson(rs.getString("contact_person"));
        vendor.setPhone(rs.getString("phone"));
        vendor.setLeadDays(JdbcUtil.getShort(rs, "lead_days"));
        return vendor;
    }
}
