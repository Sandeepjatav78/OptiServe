package com.optiserve.common.exception;

/** Thrown when a login is refused. The message is safe to show to the user. */
public class AuthenticationException extends RuntimeException {

    public AuthenticationException(String message) {
        super(message);
    }
}
