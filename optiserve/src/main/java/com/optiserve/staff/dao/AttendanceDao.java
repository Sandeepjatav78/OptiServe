package com.optiserve.staff.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.staff.entity.Attendance;

import java.time.LocalDate;
import java.util.List;

/**
 * Database operations for the attendance table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface AttendanceDao extends CrudDao<Attendance, Long> {

    /** Find by date. */
    List<Attendance> findByDate(LocalDate attDate);

    /** Find by employee. */
    List<Attendance> findByEmployee(Long employeeId);
}
