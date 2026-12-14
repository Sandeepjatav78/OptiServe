package com.optiserve.inventory.dao;

import com.optiserve.common.dao.CrudDao;
import com.optiserve.inventory.entity.Item;

import java.util.List;
import java.util.Optional;

/** Database operations for the items table. */
public interface ItemDao extends CrudDao<Item, Long> {

    Optional<Item> findByItemCode(String itemCode);

    List<Item> findLowStock();

    boolean adjustCentralQty(Long itemId, Integer delta);
}
