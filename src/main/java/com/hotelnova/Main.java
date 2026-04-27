package com.hotelnova;

import com.hotelnova.controller.AuthController;
import com.hotelnova.model.Usuario;
import com.hotelnova.ui.MenuPrincipal;
import com.hotelnova.util.AppLogger;
import com.hotelnova.util.DatabaseConnection;

import javax.swing.*;
import java.util.Optional;

public class Main {

    public static void main(String[] args) {

        AppLogger logger = AppLogger.getInstance();
        logger.info("Main", "=== HotelNova Sistema Iniciado ===");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        //Verificar conexión a Supabase antes de abrir la UI
        logger.info("Main", "Verificando conexión a Supabase...");
        boolean conexionOk = DatabaseConnection.getInstance().testConnection();

        if (!conexionOk) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar a la base de datos Supabase.\n\n" +
                    "Verifica:\n" +
                    "  • config.properties (db.url, db.user, db.password)\n" +
                    "  • Conexión a internet\n" +
                    "  • Que el proyecto Supabase esté activo",
                    "Error de Conexión",
                    JOptionPane.ERROR_MESSAGE);
            logger.error("Main", "Conexión a Supabase fallida. Aplicación terminada.");
            System.exit(1);
        }

        JOptionPane.showMessageDialog(null,
                "Bienvenido a HotelNova\n" +
                "Sistema de Gestión Hotelera v1.0\n\n" +
                "Conectado a Supabase (PostgreSQL)",
                "HotelNova", JOptionPane.INFORMATION_MESSAGE);

        AuthController authController = new AuthController();
        Optional<Usuario> usuarioOpt = authController.mostrarLogin();

        if (usuarioOpt.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Acceso denegado. La aplicación se cerrará.",
                    "Sin acceso", JOptionPane.WARNING_MESSAGE);
            logger.warn("Main", "Login fallido. Aplicación terminada.");
            System.exit(0);
        }

        Usuario usuario = usuarioOpt.get();
        new MenuPrincipal(usuario).mostrar();

        logger.info("Main", "=== HotelNova Sistema Finalizado ===");
        System.exit(0);
    }
}