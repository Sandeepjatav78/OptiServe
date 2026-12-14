package com.optiserve.staff.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.staff.entity.Employee;

import java.util.List;
import java.util.Optional;

/** Database operations for the employees table. */
public interface EmployeeDao extends CrudDao<Employee, Long> {

    Optional<Employee> findByEmpCode(String empCode);

    List<Employee> findByShift(Long shiftId);

    List<Employee> findByHomeFloor(Short homeFloor);

    boolean updateCurrentFloor(Long employeeId, Short currentFloor);
}
