package com.kennel.common;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Creates connections to the PostgreSQL database.
 * Each teammate can use different local credentials with environment variables
 * (DB_URL, DB_USER, DB_PASSWORD) so nobody has to edit or commit this file.
 */
public final class DBConnection {

    private static final String URL =
            System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/kennel");
    private static final String USER =
            System.getenv().getOrDefault("DB_USER", "postgres");
    private static final String PASSWORD =
            System.getenv().getOrDefault("DB_PASSWORD", "postgres");

    private DBConnection() {
    }

    /** Returns a new connection. The caller must close it (use try-with-resources). */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
