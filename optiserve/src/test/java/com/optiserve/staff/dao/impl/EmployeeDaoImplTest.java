package com.optiserve.staff.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.staff.entity.Employee;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class EmployeeDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final EmployeeDaoImpl dao = new EmployeeDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new Employee());

        db.verifySql("INSERT INTO employees (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsString("emp_code", "x");

        Employee found = dao.findById(1L).orElseThrow();

        assertEquals("x", found.getEmpCode());
        db.verifySql("SELECT * FROM employees WHERE employee_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<Employee> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM employees ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L));
        db.verifySql("DELETE FROM employees WHERE");
    }

    @Test
    void findByEmpCodeFiltersTheRows() throws SQLException {
        dao.findByEmpCode("x");

        db.verifySql("WHERE emp_code = ?");
    }
}
