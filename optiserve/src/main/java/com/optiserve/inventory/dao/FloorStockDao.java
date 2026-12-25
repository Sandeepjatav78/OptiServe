package com.optiserve.inventory.dao;

import com.optiserve.inventory.entity.FloorStock;

import java.util.List;
import java.util.Optional;

/** Database operations for the floor_stock table. */
public interface FloorStockDao {

    /** Adds a new floor stock and returns it as saved in the database. */
    FloorStock insert(FloorStock floorStock);

    /** Finds one floor stock by its two key values. Returns empty if there is none. */
    Optional<FloorStock> findById(Long itemId, Short floorNo);

    /** Returns all rows of the table. */
    List<FloorStock> findAll();

    /** Changes an existing floor stock. Returns true if a row was changed. */
    boolean update(FloorStock floorStock);

    /** Deletes one floor stock. Returns true if a row was deleted. */
    boolean deleteById(Long itemId, Short floorNo);

    /** Returns how many rows the table has. */
    long count();

    /** Find by floor. */
    List<FloorStock> findByFloor(Short floorNo);

    /** Find by item. */
    List<FloorStock> findByItem(Long itemId);

    /** Set quantity. */
    boolean updateQty(Long itemId, Short floorNo, Integer qty);
}
