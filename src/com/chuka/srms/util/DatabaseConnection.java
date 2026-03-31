package com.chuka.srms.util;

import com.chuka.srms.config.AppConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * ============================================================
 * LAYER: Utility Layer
 * FILE:  DatabaseConnection.java
 * ============================================================
 *
 * This is the JDBC CONNECTION FACTORY for the SRMS database.
 * All database DAO classes (StudentDAOImpl, EnrollmentDAOImpl etc.)
 * call DatabaseConnection.getConnection() to get a live JDBC connection.
 *
 * How it works:
 * 1. Static initializer block runs ONCE when the class is first loaded.
 *    It tries to load the MySQL JDBC driver first (mysql-connector-j).
 *    If not found, it falls back to the MariaDB JDBC driver.
 *    → This makes the app portable across MySQL and MariaDB installations.
 *
 * 2. getConnection() uses AppConfig (which reads system properties) to
 *    build the JDBC URL, username, and password dynamically.
 *    → This supports command-line overrides: -Dsrms.db.url, -Dsrms.db.user etc.
 *
 * Default Configuration (AppConfig):
 *   URL:      jdbc:mysql://localhost:3306/chuka_university_db
 *   User:     root
 *   Password: Codec@2005.com
 *
 * MariaDB Compatibility Note:
 *   The MySQL Connector/J (mysql-connector-j.jar) is fully compatible with
 *   MariaDB servers — no code change needed when running against MariaDB.
 */
public class DatabaseConnection {
    static {
        try {
            // First try MySQL Connector/J
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            try {
                // Then try MariaDB Connector/J if MySQL is not available
                Class.forName("org.mariadb.jdbc.Driver");
            } catch (ClassNotFoundException e2) {
                System.err.println("JDBC Driver not found. Ensure either mysql-connector-j or mariadb-java-client is in the lib/ folder.");
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            AppConfig.getDbUrl(),
            AppConfig.getDbUser(),
            AppConfig.getDbPassword()
        );
    }
}