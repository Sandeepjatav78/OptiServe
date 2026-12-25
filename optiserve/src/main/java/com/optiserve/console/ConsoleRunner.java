package com.optiserve.console;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.exception.DataAccessException;

import java.sql.Connection;
import java.sql.SQLException;

/** Starts the console application on top of a database connection. */
public class ConsoleRunner {

    private final ConnectionProvider connections;

    public ConsoleRunner(ConnectionProvider connections) {
        this.connections = connections;
    }

    /** Checks the database connection, then shows the start menu (login) until the user exits. */
    public void run() {
        System.out.println("OptiServe console");
        try (Connection con = connections.getConnection()) {
            new MainMenu(connections).show();
            System.out.println("Bye.");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /** Used by Jenkins: checks that all tables can be read. False if something is wrong. */
    public boolean smokeTest() {
        try {
            new DbSummary(connections).show();
            return true;
        } catch (DataAccessException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }
}
