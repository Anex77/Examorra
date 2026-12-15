package com.examoraa.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Creates JDBC connections for Examorra.
 *
 * <p>Database credentials are never bundled with the application. They are
 * resolved in this order:</p>
 *
 * <ol>
 *   <li>Environment variables {@code EXAMORRA_DB_URL},
 *       {@code EXAMORRA_DB_USER} and {@code EXAMORRA_DB_PASSWORD}</li>
 *   <li>A configuration file named by the {@code examorra.config} system
 *       property (for example {@code -Dexamorra.config=C:\examorra\db.properties})</li>
 *   <li>{@code config/db.properties} relative to the working directory</li>
 *   <li>{@code <user.home>/.examorra/db.properties}</li>
 *   <li>Safe defaults: local URL, {@code root} user, empty password</li>
 * </ol>
 *
 * <p>The configuration file is read from the filesystem, never from the
 * classpath, so a packaged JAR cannot contain the real credentials.</p>
 */
public final class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/examoraa";

    private static final String DEFAULT_USER =
            "root";

    private static final String CONFIG_PROPERTY =
            "examorra.config";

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

        Path configurationFile =
                resolveConfigurationFile();

        if (configurationFile == null) {

            return properties;
        }

        try (
                InputStream input =
                        Files.newInputStream(configurationFile)
        ) {

            properties.load(input);

        } catch (IOException exception) {

            exception.printStackTrace();
        }

        return properties;
    }

    private static Path resolveConfigurationFile() {

        String explicitPath =
                System.getProperty(CONFIG_PROPERTY);

        if (explicitPath != null
                && !explicitPath.isBlank()) {

            return Path.of(explicitPath);
        }

        Path projectFile =
                Path.of(
                        "config",
                        "db.properties"
                );

        if (Files.isRegularFile(projectFile)) {

            return projectFile;
        }

        String userHome =
                System.getProperty("user.home");

        if (userHome != null
                && !userHome.isBlank()) {

            Path userFile =
                    Path.of(
                            userHome,
                            ".examorra",
                            "db.properties"
                    );

            if (Files.isRegularFile(userFile)) {

                return userFile;
            }
        }

        return null;
    }
}
