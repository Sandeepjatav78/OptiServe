package com.optiserve.common.exception;

/** Thrown when a business rule refuses an action, for example "Room 101 is not available". The message is safe to show to the user. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
