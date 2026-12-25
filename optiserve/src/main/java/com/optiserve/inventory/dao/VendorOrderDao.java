package com.optiserve.inventory.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.inventory.entity.VendorOrder;

import java.util.List;

/**
 * Database operations for the vendor_orders table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface VendorOrderDao extends CrudDao<VendorOrder, Long> {

    /** Find by vendor. */
    List<VendorOrder> findByVendor(Long vendorId);

    /** Find by item. */
    List<VendorOrder> findByItem(Long itemId);

    /** Mark vendor assigned. */
    boolean markVendorAssigned(Long orderId);

    /** Mark processing. */
    boolean markProcessing(Long orderId);

    /** Mark delivered. */
    boolean markDelivered(Long orderId, Integer qtyReceived);
}
