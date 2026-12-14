package com.optiserve.inventory.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.inventory.entity.VendorOrder;

import java.util.List;

/** Database operations for the vendor_orders table. */
public interface VendorOrderDao extends CrudDao<VendorOrder, Long> {

    List<VendorOrder> findByVendor(Long vendorId);

    List<VendorOrder> findByItem(Long itemId);

    boolean markVendorAssigned(Long orderId);

    boolean markProcessing(Long orderId);

    boolean markDelivered(Long orderId, Integer qtyReceived);
}
