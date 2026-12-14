package com.optiserve.inventory.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.inventory.entity.Sector;
import com.optiserve.inventory.entity.Vendor;

import java.util.List;

/** Database operations for the vendors table. */
public interface VendorDao extends CrudDao<Vendor, Long> {

    List<Vendor> findBySector(Sector sector);
}
