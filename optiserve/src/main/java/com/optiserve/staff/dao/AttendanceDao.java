package com.optiserve.staff.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.staff.entity.Attendance;

import java.time.LocalDate;
import java.util.List;

/** Database operations for the attendance table. */
public interface AttendanceDao extends CrudDao<Attendance, Long> {

    List<Attendance> findByDate(LocalDate attDate);

    List<Attendance> findByEmployee(Long employeeId);
}
