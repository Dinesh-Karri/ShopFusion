package com.shopfusion.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static String url = "jdbc:mysql://localhost:3306/shopfusion";
    private static String user = "root";
    private static String password = "mysql80";

    static {
        loadProperties();
    }

    private static void loadProperties() {
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                Properties prop = new Properties();
                prop.load(input);
                if (prop.getProperty("db.url") != null && !prop.getProperty("db.url").isBlank()) {
                    url = prop.getProperty("db.url").trim();
                }
                if (prop.getProperty("db.user") != null && !prop.getProperty("db.user").isBlank()) {
                    user = prop.getProperty("db.user").trim();
                }
                if (prop.getProperty("db.password") != null) {
                    password = prop.getProperty("db.password").trim();
                }
            }
        } catch (Exception ignored) {
        }

        // Support environment variables override if present
        String envUrl = System.getenv("SF_DB_URL");
        if (envUrl != null && !envUrl.isBlank()) url = envUrl;

        String envUser = System.getenv("SF_DB_USER");
        if (envUser != null && !envUser.isBlank()) user = envUser;

        String envPass = System.getenv("SF_DB_PASSWORD");
        if (envPass != null) password = envPass;
    }

    private DBConnection() {
        // Prevent object creation
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }

        return DriverManager.getConnection(url, user, password);
    }
}
