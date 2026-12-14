package com.optiserve.staff.dao.impl;

import com.optiserve.common.db.JdbcHelper;
import com.optiserve.staff.dao.EmployeeDao;
import com.optiserve.staff.entity.Designation;
import com.optiserve.staff.entity.Employee;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** JDBC code for the employees table. */
public class EmployeeDaoImpl implements EmployeeDao {

    private static final String SELECT = "SELECT * FROM employees";

    private final JdbcHelper jdbc;

    public EmployeeDaoImpl(JdbcHelper jdbc) {
        this.jdbc = jdbc;
    }

    public Employee insert(Employee row) {
        String sql = "INSERT INTO employees (full_name, email, phone, designation, shift_id, home_floor, current_floor, is_active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, COALESCE(?, TRUE)) "
                + "RETURNING *";
        return jdbc.insert(sql, this::mapRow, row.getFullName(), row.getEmail(), row.getPhone(), row.getDesignation(), row.getShiftId(), row.getHomeFloor(), row.getCurrentFloor(), row.getIsActive());
    }

    public Optional<Employee> findById(Long employeeId) {
        return jdbc.queryOne(SELECT + " WHERE employee_id = ?", this::mapRow, employeeId);
    }

    public List<Employee> findAll() {
        return jdbc.queryList(SELECT + " ORDER BY employee_id", this::mapRow);
    }

    public boolean update(Employee row) {
        String sql = "UPDATE employees SET full_name = ?, email = ?, phone = ?, designation = ?, shift_id = ?, home_floor = ?, current_floor = ?, is_active = ? "
                + "WHERE employee_id = ?";
        return jdbc.update(sql, row.getFullName(), row.getEmail(), row.getPhone(), row.getDesignation(), row.getShiftId(), row.getHomeFloor(), row.getCurrentFloor(), row.getIsActive(), row.getEmployeeId()) > 0;
    }

    public boolean deleteById(Long employeeId) {
        return jdbc.update("DELETE FROM employees WHERE employee_id = ?", employeeId) > 0;
    }

    public long count() {
        return jdbc.queryLong("SELECT COUNT(*) FROM employees");
    }

    public Optional<Employee> findByEmpCode(String empCode) {
        return jdbc.queryOne(SELECT + " WHERE emp_code = ?", this::mapRow, empCode);
    }

    public List<Employee> findByShift(Long shiftId) {
        return jdbc.queryList(SELECT + " WHERE shift_id = ? ORDER BY employee_id", this::mapRow, shiftId);
    }

    public List<Employee> findByHomeFloor(Short homeFloor) {
        return jdbc.queryList(SELECT + " WHERE home_floor = ? ORDER BY employee_id", this::mapRow, homeFloor);
    }

    public boolean updateCurrentFloor(Long employeeId, Short currentFloor) {
        String sql = "UPDATE employees SET current_floor = ? "
                + "WHERE employee_id = ?";
        return jdbc.update(sql, currentFloor, employeeId) > 0;
    }

    /** Turns the current database row into an object. */
    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee row = new Employee();
        row.setEmployeeId(rs.getObject("employee_id", Long.class));
        row.setEmpCode(rs.getString("emp_code"));
        row.setFullName(rs.getString("full_name"));
        row.setEmail(rs.getString("email"));
        row.setPhone(rs.getString("phone"));
        row.setDesignation(JdbcHelper.getEnum(rs, "designation", Designation.class));
        row.setShiftId(rs.getObject("shift_id", Long.class));
        row.setHomeFloor(JdbcHelper.getShort(rs, "home_floor"));
        row.setCurrentFloor(JdbcHelper.getShort(rs, "current_floor"));
        row.setIsActive(rs.getObject("is_active", Boolean.class));
        row.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        return row;
    }
}
