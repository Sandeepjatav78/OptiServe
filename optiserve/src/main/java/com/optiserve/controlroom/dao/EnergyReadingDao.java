package com.optiserve.controlroom.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.controlroom.entity.EnergyReading;

import java.time.LocalDate;
import java.util.List;

/**
 * Database operations for the energy_readings table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface EnergyReadingDao extends CrudDao<EnergyReading, Long> {

    /** Find by date. */
    List<EnergyReading> findByDate(LocalDate readingDate);

    /** Find by room. */
    List<EnergyReading> findByRoom(Integer roomNo);

    /** Over threshold. */
    List<EnergyReading> findOverThreshold();
}
