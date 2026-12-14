package com.optiserve.controlroom.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.controlroom.entity.EnergyReading;

import java.time.LocalDate;
import java.util.List;

/** Database operations for the energy_readings table. */
public interface EnergyReadingDao extends CrudDao<EnergyReading, Long> {

    List<EnergyReading> findByDate(LocalDate readingDate);

    List<EnergyReading> findByRoom(Integer roomNo);

    List<EnergyReading> findOverThreshold();
}
