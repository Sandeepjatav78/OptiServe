package com.optiserve.inventory.dao;

import com.optiserve.inventory.entity.FloorStock;

import java.util.List;
import java.util.Optional;

/** Database operations for the floor_stock table. */
public interface FloorStockDao {

    /** Adds a row and returns it as saved. */
    FloorStock insert(FloorStock row);

    /** One row by its two key columns. */
    Optional<FloorStock> findById(Long itemId, Short floorNo);

    /** All rows. */
    List<FloorStock> findAll();

    /** Changes a row. True if it was changed. */
    boolean update(FloorStock row);

    /** Removes a row. True if it was removed. */
    boolean deleteById(Long itemId, Short floorNo);

    /** Number of rows. */
    long count();

    List<FloorStock> findByFloor(Short floorNo);

    List<FloorStock> findByItem(Long itemId);

    boolean updateQty(Long itemId, Short floorNo, Integer qty);
}
