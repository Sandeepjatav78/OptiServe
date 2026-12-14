package com.optiserve.common.dao;

import java.util.List;
import java.util.Optional;

/** The operations every table with a single-column key has. T = entity, K = key type. */
public interface CrudDao<T, K> {

    /** Adds a row and returns it as saved. */
    T insert(T row);

    /** One row by its key. */
    Optional<T> findById(K id);

    /** All rows. */
    List<T> findAll();

    /** Changes a row. True if it was changed. */
    boolean update(T row);

    /** Removes a row. True if it was removed. */
    boolean deleteById(K id);

    /** Number of rows. */
    long count();
}
