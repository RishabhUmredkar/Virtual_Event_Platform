package platform.config;

import java.io.File;

public final class AppConfig {

    private static final String DEFAULT_DB_URL = "jdbc:mysql://localhost:3306/Virtual_Event_platform";
    private static final String DEFAULT_DB_USER = "root";
    private static final String DEFAULT_DB_PASSWORD = "abc123";
    private static final String DEFAULT_DB_DRIVER = "com.mysql.cj.jdbc.Driver";

    private AppConfig() {
    }

    public static String dbUrl() {
        return value("virtualevent.db.url", DEFAULT_DB_URL);
    }

    public static String dbUser() {
        return value("virtualevent.db.user", DEFAULT_DB_USER);
    }

    public static String dbPassword() {
        return value("virtualevent.db.password", DEFAULT_DB_PASSWORD);
    }

    public static String dbDriver() {
        return value("virtualevent.db.driver", DEFAULT_DB_DRIVER);
    }

    public static String uploadRoot() {
        String configured = System.getProperty("virtualevent.upload.root");
        if (configured == null || configured.trim().isEmpty()) {
            configured = System.getenv("VIRTUAL_EVENT_UPLOAD_ROOT");
        }
        if (configured == null || configured.trim().isEmpty()) {
            configured = new File("WebContent").getAbsolutePath();
        }
        return configured;
    }

    private static String value(String key, String fallback) {
        String configured = System.getProperty(key);
        if (configured == null || configured.trim().isEmpty()) {
            configured = System.getenv(key.toUpperCase().replace('.', '_'));
        }
        return (configured == null || configured.trim().isEmpty()) ? fallback : configured;
    }
}
