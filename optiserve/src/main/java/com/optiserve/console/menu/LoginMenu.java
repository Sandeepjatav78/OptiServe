package com.optiserve.console.menu;

import com.optiserve.auth.bo.AuthBO;
import com.optiserve.auth.bo.Session;
import com.optiserve.common.exception.AuthenticationException;
import com.optiserve.common.util.ConsoleInput;
import com.optiserve.common.util.Validation;

import java.util.Optional;

/** Asks for the username and password and tries to log in. */
public class LoginMenu {

    private final AuthBO authBO;

    public LoginMenu(AuthBO authBO) {
        this.authBO = authBO;
    }

    /** Returns who logged in, or nothing if the login was refused. */
    public Optional<Session> show() {
        System.out.println("\n--- Login ---");
        String username = ConsoleInput.readString("username", true, null, Validation::loginUsername);
        String password = ConsoleInput.readPassword("password", Validation::password);
        try {
            Session session = authBO.login(username, password);
            System.out.println("\nWelcome, " + session.fullName() + " (" + session.roleLabel() + ")");
            return Optional.of(session);
        } catch (AuthenticationException e) {
            System.out.println("Error: " + e.getMessage());
            return Optional.empty();
        }
    }
}
