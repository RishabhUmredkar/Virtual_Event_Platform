package platform.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import platform.config.AppConfig;

public final class Db {

    private Db() {
    }

    public static Connection getConnection() throws ClassNotFoundException, SQLException {
        Class.forName(AppConfig.dbDriver());
        return DriverManager.getConnection(AppConfig.dbUrl(), AppConfig.dbUser(), AppConfig.dbPassword());
    }
}
