package com.optiserve.auth.dao;

import com.optiserve.auth.entity.UserFloor;

import java.util.List;
import java.util.Optional;

/** Database operations for the user_floors table. */
public interface UserFloorDao {

    /** Adds a row and returns it as saved. */
    UserFloor insert(UserFloor row);

    /** One row by its two key columns. */
    Optional<UserFloor> findById(Long userId, Short floorNo);

    /** All rows. */
    List<UserFloor> findAll();

    /** Replaces one floor_no with another. True if a row was changed. */
    boolean update(Long userId, Short oldFloorNo, Short newFloorNo);

    /** Removes a row. True if it was removed. */
    boolean deleteById(Long userId, Short floorNo);

    /** Number of rows. */
    long count();

    List<UserFloor> findByUser(Long userId);

    int deleteAllForUser(Long userId);
}
