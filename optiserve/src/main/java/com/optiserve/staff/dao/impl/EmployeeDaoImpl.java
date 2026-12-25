package com.optiserve.staff.dao.impl;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcUtil;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.staff.dao.EmployeeDao;
import com.optiserve.staff.entity.Designation;
import com.optiserve.staff.entity.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reads and writes the employees table with plain JDBC. */
public class EmployeeDaoImpl implements EmployeeDao {
    private final ConnectionProvider connections;

    public EmployeeDaoImpl(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Employee insert(Employee employee) {
        String sql = "INSERT INTO employees (full_name, email, phone, designation, shift_id, home_floor, current_floor, is_active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, COALESCE(?, TRUE)) "
                + "RETURNING *";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, employee.getFullName());
            ps.setString(2, employee.getEmail());
            ps.setString(3, employee.getPhone());
            ps.setString(4, JdbcUtil.name(employee.getDesignation()));
            ps.setObject(5, employee.getShiftId());
            ps.setObject(6, employee.getHomeFloor());
            ps.setObject(7, employee.getCurrentFloor());
            ps.setObject(8, employee.getIsActive());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Employee> findById(Long employeeId) {
        String sql = "SELECT * FROM employees "
                + "WHERE employee_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, employeeId);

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

    public List<Employee> findAll() {
        String sql = "SELECT * FROM employees "
                + "ORDER BY employee_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Employee> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean update(Employee employee) {
        String sql = "UPDATE employees "
                + "SET full_name = ?, email = ?, phone = ?, designation = ?, shift_id = ?, home_floor = ?, current_floor = ?, is_active = ? "
                + "WHERE employee_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, employee.getFullName());
            ps.setString(2, employee.getEmail());
            ps.setString(3, employee.getPhone());
            ps.setString(4, JdbcUtil.name(employee.getDesignation()));
            ps.setObject(5, employee.getShiftId());
            ps.setObject(6, employee.getHomeFloor());
            ps.setObject(7, employee.getCurrentFloor());
            ps.setObject(8, employee.getIsActive());
            ps.setObject(9, employee.getEmployeeId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean deleteById(Long employeeId) {
        String sql = "DELETE FROM employees "
                + "WHERE employee_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, employeeId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM employees";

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

    public Optional<Employee> findByEmpCode(String empCode) {
        String sql = "SELECT * FROM employees "
                + "WHERE emp_code = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, empCode);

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

    public List<Employee> findByShift(Long shiftId) {
        String sql = "SELECT * FROM employees "
                + "WHERE shift_id = ? "
                + "ORDER BY employee_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, shiftId);

            try (ResultSet rs = ps.executeQuery()) {
                List<Employee> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Employee> findByHomeFloor(Short homeFloor) {
        String sql = "SELECT * FROM employees "
                + "WHERE home_floor = ? "
                + "ORDER BY employee_id";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, homeFloor);

            try (ResultSet rs = ps.executeQuery()) {
                List<Employee> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public boolean updateCurrentFloor(Long employeeId, Short currentFloor) {
        String sql = "UPDATE employees "
                + "SET current_floor = ? "
                + "WHERE employee_id = ?";

        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, currentFloor);
            ps.setObject(2, employeeId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Builds one employee from the current row of the result. */
    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setEmployeeId(rs.getObject("employee_id", Long.class));
        employee.setEmpCode(rs.getString("emp_code"));
        employee.setFullName(rs.getString("full_name"));
        employee.setEmail(rs.getString("email"));
        employee.setPhone(rs.getString("phone"));
        employee.setDesignation(JdbcUtil.getEnum(rs, "designation", Designation.class));
        employee.setShiftId(rs.getObject("shift_id", Long.class));
        employee.setHomeFloor(JdbcUtil.getShort(rs, "home_floor"));
        employee.setCurrentFloor(JdbcUtil.getShort(rs, "current_floor"));
        employee.setIsActive(rs.getObject("is_active", Boolean.class));
        employee.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        return employee;
    }
}
