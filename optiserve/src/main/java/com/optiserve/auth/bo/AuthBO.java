package com.optiserve.auth.bo;

/** Business rules of the login. */
public interface AuthBO {

    /**
     * Checks the username and password and returns who logged in.
     *
     * @throws com.optiserve.common.exception.AuthenticationException with a message for the user if the login is refused
     */
    Session login(String username, String password);
}
