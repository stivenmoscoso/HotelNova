package com.hotelnova.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {

    private static final Properties props = new Properties();
    private static AppConfig instance;

    private AppConfig() {
        try (InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("config.properties")) {

            if (is == null) {
                throw new RuntimeException(
                    "No se encontró config.properties en resources/");
            }
            props.load(is);
            validarPropiedadesRequeridas();

        } catch (IOException e) {
            throw new RuntimeException(
                "Error al cargar config.properties: " + e.getMessage(), e);
        }
    }

    private void validarPropiedadesRequeridas() {
        String[] requeridas = {"db.url", "db.user", "db.password", "iva"};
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