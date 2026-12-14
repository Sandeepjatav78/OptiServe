package com.optiserve.console;

import com.optiserve.common.db.ConnectionProvider;
import com.optiserve.common.db.JdbcHelper;
import com.optiserve.common.exception.DataAccessException;

/** Starts the console application on top of a database connection. */
public class ConsoleRunner {

    private final JdbcHelper jdbc;

    public ConsoleRunner(ConnectionProvider connections) {
        this.jdbc = new JdbcHelper(connections);
    }

    /** Shows the DB summary, then the main menu until the user exits. */
    public void run() {
        System.out.println("OptiServe console");
        try {
            new DbSummary(jdbc).show();
        } catch (DataAccessException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }
        new MainMenu(jdbc).show();
        System.out.println("Bye.");
    }

    /** Used by Jenkins: checks that all tables can be read. False if something is wrong. */
    public boolean smokeTest() {
        try {
            new DbSummary(jdbc).show();
            return true;
        } catch (DataAccessException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }
}
