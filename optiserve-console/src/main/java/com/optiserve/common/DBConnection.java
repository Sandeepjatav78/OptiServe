package com.optiserve.common;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens JDBC connections to the OptiServe PostgreSQL database.
 *
 * Settings are read, in this order (later ones win):
 *   1. db.properties on the classpath (src/main/resources), if present
 *   2. db.properties in the folder you run the program from
 *   3. environment variables DB_URL, DB_USER, DB_PASSWORD
 */
public final class DBConnection {

    private static final String FILE_NAME = "db.properties";

    private static String url;
    private static String user;
    private static String password;

    private DBConnection() {
    }

    private static synchronized void loadSettings() {
        if (url != null) {
            return;
        }
        Properties props = new Properties();

        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(FILE_NAME)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new DataAccessException("Could not read " + FILE_NAME + " from the classpath", e);
        }

        Path local = Path.of(FILE_NAME);
        if (Files.exists(local)) {
            try (InputStream in = new FileInputStream(local.toFile())) {
                props.load(in);
            } catch (IOException e) {
                throw new DataAccessException("Could not read " + local.toAbsolutePath(), e);
            }
        }

        url = firstNonBlank(System.getenv("DB_URL"), props.getProperty("db.url"));
        user = firstNonBlank(System.getenv("DB_USER"), props.getProperty("db.user"));
        password = firstNonBlank(System.getenv("DB_PASSWORD"), props.getProperty("db.password"));

        if (url == null || user == null) {
            throw new DataAccessException("Database settings missing. Copy db.properties.example to "
                    + "db.properties and fill in db.url, db.user and db.password.");
        }
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a.trim();
        }
        return (b != null && !b.isBlank()) ? b.trim() : null;
    }

    /** Returns a new connection. Always close it (use try-with-resources). */
    public static Connection getConnection() {
        loadSettings();
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DataAccessException("Could not connect to the database: " + e.getMessage(), e);
        }
    }

    /** The URL without the password, for display. */
    public static String describe() {
        loadSettings();
        return url + " (user " + user + ")";
    }
}
