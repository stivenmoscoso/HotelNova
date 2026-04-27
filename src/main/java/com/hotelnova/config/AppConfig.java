package com.hotelnova.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {

    private static final Properties props = new Properties();
    private static AppConfig instance;

    private AppConfig() {
        // Load config.properties from classpath if present.
        // For public repos, secrets should be provided via environment variables.
        try (InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            throw new RuntimeException(
                "Error al cargar config.properties: " + e.getMessage(), e);
        }

        aplicarOverridesDesdeEnv();
        validarPropiedadesRequeridas();
    }

    private void aplicarOverridesDesdeEnv() {
        // Database
        setIfEnvPresent("db.url", "HOTELNOVA_DB_URL");
        setIfEnvPresent("db.user", "HOTELNOVA_DB_USER");
        setIfEnvPresent("db.password", "HOTELNOVA_DB_PASSWORD");

        // Business params / paths (optional)
        setIfEnvPresent("horaCheckIn", "HOTELNOVA_HORA_CHECKIN");
        setIfEnvPresent("horaCheckOut", "HOTELNOVA_HORA_CHECKOUT");
        setIfEnvPresent("iva", "HOTELNOVA_IVA");
        setIfEnvPresent("export.dir", "HOTELNOVA_EXPORT_DIR");
        setIfEnvPresent("log.file", "HOTELNOVA_LOG_FILE");
    }

    private void setIfEnvPresent(String propertyKey, String envKey) {
        String value = System.getenv(envKey);
        if (value != null && !value.isBlank()) {
            props.setProperty(propertyKey, value);
        }
    }

    private void validarPropiedadesRequeridas() {
        String[] requeridas = {"db.url", "db.user", "db.password"};
        for (String key : requeridas) {
            if (props.getProperty(key) == null || props.getProperty(key).isBlank()) {
                throw new RuntimeException(
                    "Propiedad requerida faltante en config.properties: " + key);
            }
        }
    }

    public static synchronized AppConfig getInstance() {
        if (instance == null) instance = new AppConfig();
        return instance;
    }

    public String getDbUrl()      { return props.getProperty("db.url"); }
    public String getDbUser()     { return props.getProperty("db.user"); }
    public String getDbPassword() { return props.getProperty("db.password"); }

    public int getHoraCheckIn() {
        return Integer.parseInt(props.getProperty("horaCheckIn", "15"));
    }
    public int getHoraCheckOut() {
        return Integer.parseInt(props.getProperty("horaCheckOut", "12"));
    }
    public double getIva() {
        return Double.parseDouble(props.getProperty("iva", "0.19"));
    }
    public String getExportDir() {
        return props.getProperty("export.dir", "exports/");
    }
    public String getLogFile() {
        return props.getProperty("log.file", "app.log");
    }
}
