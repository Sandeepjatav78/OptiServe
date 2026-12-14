package com.optiserve;

import com.optiserve.console.ConsoleRunner;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;

/** Checks that the application reports a database problem instead of crashing. No keyboard input needed. */
class OptiserveApplicationTests {

    @Test
    void smokeTestFailsWhenTheDatabaseIsUnreachable() {
        ConsoleRunner runner = new ConsoleRunner(() -> {
            throw new SQLException("no database here");
        });

        assertFalse(runner.smokeTest());
    }
}
