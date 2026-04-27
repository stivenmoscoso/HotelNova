package com.hotelnova.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import com.hotelnova.config.AppConfig;
import com.hotelnova.util.AppLogger;

public class DatabaseConnection {

    private static DatabaseConnection instance;
    private final AppConfig config;
    private final AppLogger logger = AppLogger.getInstance();

    private DatabaseConnection() {
        this.config = AppConfig.getInstance();
        try {
            // Driver PostgreSQL
            Class.forName("org.postgresql.Driver");
            logger.info("DatabaseConnection", "Driver PostgreSQL cargado correctamente.");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                "Driver PostgreSQL no encontrado. Verifica el pom.xml.", e);
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {

    Properties props = new Properties();
    props.setProperty("user", config.getDbUser());
    props.setProperty("password", config.getDbPassword());

    Connection conn = DriverManager.getConnection(config.getDbUrl(), props);

    logger.info("DatabaseConnection", "Conexión a Supabase establecida.");
    return conn;
}

    /**
     * Verifica que la conexión esté disponible al iniciar la app.
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            boolean ok = conn.isValid(5);
            if (ok) {
                logger.info("DatabaseConnection", "Test de conexión exitoso.");
            }
            return ok;
        } catch (SQLException e) {
            logger.error("DatabaseConnection.testConnection",
                        "No se pudo conectar: " + e.getMessage());
            return false;
        }
    }
}