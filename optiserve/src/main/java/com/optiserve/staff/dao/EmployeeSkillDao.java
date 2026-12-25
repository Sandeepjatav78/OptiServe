package com.optiserve.staff.dao;

import com.optiserve.staff.entity.EmployeeSkill;

import java.util.List;
import java.util.Optional;

/** Database operations for the employee_skills table. */
public interface EmployeeSkillDao {

    /** Adds a new employee skill and returns it as saved in the database. */
    EmployeeSkill insert(EmployeeSkill employeeSkill);

    /** Finds one employee skill by its two key values. Returns empty if there is none. */
    Optional<EmployeeSkill> findById(Long employeeId, Long skillId);

    /** Returns all rows of the table. */
    List<EmployeeSkill> findAll();

    /** Changes an existing employee skill. Returns true if a row was changed. */
    boolean update(EmployeeSkill employeeSkill);

    /** Deletes one employee skill. Returns true if a row was deleted. */
    boolean deleteById(Long employeeId, Long skillId);

    /** Returns how many rows the table has. */
    long count();

    /** Find by employee. */
    List<EmployeeSkill> findByEmployee(Long employeeId);

    /** Find by skill. */
    List<EmployeeSkill> findBySkill(Long skillId);
}
