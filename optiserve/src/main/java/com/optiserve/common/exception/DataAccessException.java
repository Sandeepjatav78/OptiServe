package com.optiserve.common.exception;

/** Thrown when a database call fails. The message is short enough to print on one line. */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
