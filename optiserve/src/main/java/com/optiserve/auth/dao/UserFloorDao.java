package com.optiserve.auth.dao;

import com.optiserve.auth.entity.UserFloor;

import java.util.List;
import java.util.Optional;

/** Database operations for the user_floors table. */
public interface UserFloorDao {

    /** Adds a new user floor and returns it as saved in the database. */
    UserFloor insert(UserFloor userFloor);

    /** Finds one user floor by its two key values. Returns empty if there is none. */
    Optional<UserFloor> findById(Long userId, Short floorNo);

    /** Returns all rows of the table. */
    List<UserFloor> findAll();

    /** Replaces one floor_no with another for the same user_id. Returns true if a row was changed. */
    boolean update(Long userId, Short oldFloorNo, Short newFloorNo);

    /** Deletes one user floor. Returns true if a row was deleted. */
    boolean deleteById(Long userId, Short floorNo);

    /** Returns how many rows the table has. */
    long count();

    /** Find by user. */
    List<UserFloor> findByUser(Long userId);

    /** Delete all floors of a user. */
    int deleteAllForUser(Long userId);
}
