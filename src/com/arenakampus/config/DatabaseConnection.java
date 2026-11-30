package com.arenakampus.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final String CONFIG_FILE_NAME = "db.properties";
    private static String url;
    private static String user;
    private static String password;
    private static boolean loaded = false;

    private DatabaseConnection() {
    }

    private static synchronized void loadProperties() throws SQLException {
        if (loaded) {
            return;
        }
        Properties props = new Properties();
        boolean found = false;

        File rootFile = new File(CONFIG_FILE_NAME);
        if (rootFile.exists() && rootFile.isFile()) {
            try (InputStream in = new FileInputStream(rootFile)) {
                props.load(in);
                found = true;
            } catch (IOException e) {
                throw new SQLException("Gagal membaca file db.properties di root proyek: " + e.getMessage(), e);
            }
        }

        if (!found) {
            try (InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream(CONFIG_FILE_NAME)) {
                if (in != null) {
                    props.load(in);
                    found = true;
                }
            } catch (IOException e) {
                throw new SQLException("Gagal membaca db.properties dari classpath: " + e.getMessage(), e);
            }
        }

        if (!found) {
            throw new SQLException(
                    "File konfigurasi 'db.properties' tidak ditemukan. "
                            + "Salin 'db.properties.example' menjadi 'db.properties' dan isi kredensial PostgreSQL Anda."
            );
        }

        url = props.getProperty("db.url", "").trim();
        user = props.getProperty("db.user", "").trim();
        password = props.getProperty("db.password", "");

        if (url.isEmpty() || user.isEmpty()) {
            throw new SQLException("Konfigurasi db.url atau db.user pada db.properties masih kosong.");
        }
        loaded = true;
    }

    public static Connection getConnection() throws SQLException {
        loadProperties();
        return DriverManager.getConnection(url, user, password);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
