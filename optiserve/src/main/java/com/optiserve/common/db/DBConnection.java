package com.optiserve.common.db;

import com.optiserve.common.exception.DataAccessException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Opens JDBC connections to PostgreSQL.
 *
 * Settings come from application.properties. A value written as ${NAME} is read from the
 * environment variable NAME, so no password is stored in the code. A local, git-ignored
 * file application-local.properties (next to pom.xml) may override any setting.
 */
public class DBConnection implements ConnectionProvider {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([A-Za-z0-9_]+)}");
    private static final Path LOCAL_FILE = Path.of("application-local.properties");

    private final String url;
    private final String username;
    private final String password;

    public DBConnection() {
        Properties settings = loadSettings();
        url = value(settings, "spring.datasource.url");
        username = value(settings, "spring.datasource.username");
        password = value(settings, "spring.datasource.password");
    }

    public Connection getConnection() throws SQLException {
        if (url.isEmpty() || username.isEmpty()) {
            throw new SQLException("Database settings missing. Set DB_URL, DB_USER and DB_PASSWORD (see README.md).");
        }
        return DriverManager.getConnection(url, username, password);
    }

    private static Properties loadSettings() {
        Properties settings = new Properties();
        try (InputStream in = DBConnection.class.getResourceAsStream("/application.properties")) {
            if (in != null) {
                settings.load(in);
            }
            if (Files.exists(LOCAL_FILE)) {
                try (InputStream local = new FileInputStream(LOCAL_FILE.toFile())) {
                    settings.load(local);
                }
            }
        } catch (IOException e) {
            throw new DataAccessException("Could not read the database settings: " + e.getMessage(), e);
        }
        return settings;
    }

    /** Reads one setting and replaces ${NAME} with the environment variable NAME. */
    private static String value(Properties settings, String key) {
        Matcher m = PLACEHOLDER.matcher(settings.getProperty(key, ""));
        StringBuilder result = new StringBuilder();
        while (m.find()) {
            String env = System.getenv(m.group(1));
            m.appendReplacement(result, Matcher.quoteReplacement(env == null ? "" : env));
        }
        m.appendTail(result);
        return result.toString().trim();
    }
}
