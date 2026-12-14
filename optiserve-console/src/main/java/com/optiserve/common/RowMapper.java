package com.optiserve.common;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Converts the current row of a ResultSet into one entity object. */
@FunctionalInterface
public interface RowMapper<T> {
    T mapRow(ResultSet rs) throws SQLException;
}
