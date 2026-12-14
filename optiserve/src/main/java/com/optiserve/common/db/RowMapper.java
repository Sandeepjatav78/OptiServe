package com.optiserve.common.db;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Converts the current row of a ResultSet into one object. */
public interface RowMapper<T> {

    T mapRow(ResultSet rs) throws SQLException;
}
