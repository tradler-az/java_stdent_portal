package com.chuka.srms.config;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class AppConfig {
    private AppConfig() {
    }

    public static PersistenceMode getPersistenceMode() {
        return PersistenceMode.from(System.getProperty("srms.persistence", "file"));
    }

    public static Path getDataDirectory() {
        return Paths.get(System.getProperty("srms.dataDir", "data"));
    }

    public static String getDbUrl() {
        return System.getProperty("srms.db.url",
                "jdbc:mysql://localhost:3306/chuka_university_db?useSSL=false&serverTimezone=UTC");
    }

    public static String getDbUser() {
        return System.getProperty("srms.db.user", "root");
    }

    public static String getDbPassword() {
        return System.getProperty("srms.db.password", "Codec@2005.com");
    }
}
