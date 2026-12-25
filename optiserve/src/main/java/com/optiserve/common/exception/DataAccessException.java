package com.optiserve.common.exception;

import java.sql.SQLException;

/** Thrown when a database call fails. The message is short enough to print on one line. */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    /** Wraps an SQLException and keeps PostgreSQL's own message (for example which rule failed). */
    public DataAccessException(SQLException e) {
        super(String.valueOf(e.getMessage()).replace("\n  Detail:", " -").replace("\n", " "), e);
    }
}
