package com.hotelnova.util;

import com.hotelnova.config.AppConfig;
import java.io.IOException;
import java.util.logging.*;

public class AppLogger {
    private static AppLogger instance;
    private final Logger logger;

    private AppLogger() {
        logger = Logger.getLogger("HotelNova");
        logger.setLevel(Level.ALL);

        // Handler para consola
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setFormatter(new SimpleFormatter());
        logger.addHandler(consoleHandler);

        // Handler para archivo
        try {
            String logFile = AppConfig.getInstance().getLogFile();
            FileHandler fileHandler = new FileHandler(logFile, true);
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
        } catch (IOException e) {
            logger.warning("No se pudo crear el archivo de log: " + e.getMessage());
        }

        logger.setUseParentHandlers(false);
    }

    public static synchronized AppLogger getInstance() {
        if (instance == null) {
            instance = new AppLogger();
        }
        return instance;
    }

    public void info(String metodo, String mensaje) {
        logger.info(String.format("[%s] %s", metodo, mensaje));
    }

    public void error(String metodo, String mensaje) {
        logger.severe(String.format("[%s] ERROR - %s", metodo, mensaje));
    }

    public void warn(String metodo, String mensaje) {
        logger.warning(String.format("[%s] WARN - %s", metodo, mensaje));
    }

    // Simula trazas de llamadas HTTP
    public void httpLog(String method, String endpoint, int status, String detalle) {
        logger.info(String.format("[HTTP] %s %s -> %d | %s", method, endpoint, status, detalle));
    }
}