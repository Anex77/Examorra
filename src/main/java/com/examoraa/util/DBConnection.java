package com.examoraa.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Creates JDBC connections for Examorra.
 *
 * <p>Database credentials are intentionally kept out of source control.
 * They are resolved in this order:</p>
 *
 * <ol>
 *   <li>Environment variables: {@code EXAMORRA_DB_URL},
 *       {@code EXAMORRA_DB_USER}, {@code EXAMORRA_DB_PASSWORD}</li>
 *   <li>The classpath resource {@code db.properties} (ignored by git;
 *       see {@code db.properties.example})</li>
 *   <li>Safe defaults: local URL, {@code root} user, empty password</li>
 * </ol>
 */
public final class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/examoraa";

    private static final String DEFAULT_USER =
            "root";

    private static final Properties CONFIG =
            loadConfig();

    private DBConnection() {
        // Utility class.
    }

    public static Connection getConnection() throws SQLException {

        String url =
                resolve(
                        "EXAMORRA_DB_URL",
                        "db.url",
                        DEFAULT_URL
                );

        String user =
                resolve(
                        "EXAMORRA_DB_USER",
                        "db.user",
                        DEFAULT_USER
                );

        String password =
                resolve(
                        "EXAMORRA_DB_PASSWORD",
                        "db.password",
                        ""
                );

        return DriverManager.getConnection(
                url,
                user,
                password
        );
    }

    private static String resolve(
            String environmentVariable,
            String propertyName,
            String fallback
    ) {

        String environmentValue =
                System.getenv(environmentVariable);

        if (environmentValue != null
                && !environmentValue.isBlank()) {

            return environmentValue;
        }

        String propertyValue =
                CONFIG.getProperty(propertyName);

        if (propertyValue != null) {

            return propertyValue;
        }

        return fallback;
    }

    private static Properties loadConfig() {

        Properties properties =
                new Properties();

        try (
                InputStream input =
                        DBConnection.class.getResourceAsStream(
                                "/db.properties"
                        )
        ) {

            if (input != null) {

                properties.load(input);
            }

        } catch (IOException exception) {

            exception.printStackTrace();
        }

        return properties;
    }
}
