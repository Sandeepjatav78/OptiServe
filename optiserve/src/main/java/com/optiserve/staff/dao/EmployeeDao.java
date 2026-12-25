package com.optiserve.staff.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.staff.entity.Employee;

import java.util.List;
import java.util.Optional;

/**
 * Database operations for the employees table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface EmployeeDao extends CrudDao<Employee, Long> {

    /** Find by employee code. */
    Optional<Employee> findByEmpCode(String empCode);

    /** Find by shift. */
    List<Employee> findByShift(Long shiftId);

    /** Find by home floor. */
    List<Employee> findByHomeFloor(Short homeFloor);

    /** Update current floor. */
    boolean updateCurrentFloor(Long employeeId, Short currentFloor);
}
