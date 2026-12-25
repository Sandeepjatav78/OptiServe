package com.optiserve.inventory.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.inventory.entity.Item;

import java.util.List;
import java.util.Optional;

/**
 * Database operations for the items table.
 * insert, findById, findAll, update, deleteById and count come from CrudDao.
 * Only the methods that are special to this table are listed below.
 */
public interface ItemDao extends CrudDao<Item, Long> {

    /** Find by item code. */
    Optional<Item> findByItemCode(String itemCode);

    /** Low stock items. */
    List<Item> findLowStock();

    /** Add / remove central quantity. */
    boolean adjustCentralQty(Long itemId, Integer delta);
}
