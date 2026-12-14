package com.optiserve.staff.dao;

import com.optiserve.staff.entity.EmployeeSkill;

import java.util.List;
import java.util.Optional;

/** Database operations for the employee_skills table. */
public interface EmployeeSkillDao {

    /** Adds a row and returns it as saved. */
    EmployeeSkill insert(EmployeeSkill row);

    /** One row by its two key columns. */
    Optional<EmployeeSkill> findById(Long employeeId, Long skillId);

    /** All rows. */
    List<EmployeeSkill> findAll();

    /** Changes a row. True if it was changed. */
    boolean update(EmployeeSkill row);

    /** Removes a row. True if it was removed. */
    boolean deleteById(Long employeeId, Long skillId);

    /** Number of rows. */
    long count();

    List<EmployeeSkill> findByEmployee(Long employeeId);

    List<EmployeeSkill> findBySkill(Long skillId);
}
