package com.optiserve.common.db;

import java.sql.Connection;
import java.sql.SQLException;

/** Gives out database connections. The real one is DBConnection; tests use a fake one. */
public interface ConnectionProvider {

    Connection getConnection() throws SQLException;
}
