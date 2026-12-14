package com.optiserve.common;

/** Unchecked exception thrown by every DAO when a database call fails. */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
