package com.optiserve.inventory.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.inventory.entity.Sector;
import com.optiserve.inventory.entity.Vendor;

import java.util.List;

/**
 * Database operations for the vendors table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface VendorDao extends CrudDao<Vendor, Long> {

    /** Find by sector. */
    List<Vendor> findBySector(Sector sector);
}
