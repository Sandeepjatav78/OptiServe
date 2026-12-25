package com.optiserve.staff.dao.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.optiserve.staff.entity.EmployeeSkill;
import com.optiserve.support.FakeDb;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

class EmployeeSkillDaoImplTest {

    private final FakeDb db = new FakeDb();
    private final EmployeeSkillDaoImpl dao = new EmployeeSkillDaoImpl(db.connections());

    @Test
    void insertRunsInsertStatement() throws SQLException {
        dao.insert(new EmployeeSkill());

        db.verifySql("INSERT INTO employee_skills (");
    }

    @Test
    void findByIdMapsTheRow() throws SQLException {
        db.returnsObject("employee_id", Long.class, 7L);

        EmployeeSkill found = dao.findById(1L, 1L).orElseThrow();

        assertEquals(7L, found.getEmployeeId());
        db.verifySql("SELECT * FROM employee_skills WHERE employee_id = ?");
    }

    @Test
    void findAllReturnsEveryRow() throws SQLException {
        List<EmployeeSkill> rows = dao.findAll();

        assertEquals(1, rows.size());
        db.verifySql("SELECT * FROM employee_skills ORDER BY");
    }

    @Test
    void deleteByIdReportsWhetherARowWasRemoved() throws SQLException {
        db.changesRows(1);

        assertTrue(dao.deleteById(1L, 1L));
        db.verifySql("DELETE FROM employee_skills WHERE");
    }

    @Test
    void findByEmployeeFiltersTheRows() throws SQLException {
        dao.findByEmployee(1L);

        db.verifySql("WHERE employee_id = ?");
    }
}
