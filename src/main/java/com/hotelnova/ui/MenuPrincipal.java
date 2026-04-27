package com.hotelnova.ui;

import com.hotelnova.controller.*;
import com.hotelnova.model.Usuario;
import com.hotelnova.service.ExportService;
import com.hotelnova.service.HabitacionService;
import com.hotelnova.service.ReservaService;
import com.hotelnova.util.AppLogger;

import javax.swing.*;

public class MenuPrincipal {

    private final Usuario usuarioActual;
    private final AppLogger logger = AppLogger.getInstance();

    private final HabitacionController habitacionCtrl = new HabitacionController();
    private final HuespedController huespedCtrl = new HuespedController();
    private final ReservaController reservaCtrl = new ReservaController();
    private final UsuarioController usuarioCtrl = new UsuarioController();
    private final ExportService exportService = new ExportService(
            new HabitacionService(), new ReservaService());

    public MenuPrincipal(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
    }

    public void mostrar() {
        String[] opciones = {
            "1. 🛏 Habitaciones",
            "2. 👤 Huéspedes",
            "3. 📅 Reservas",
            "4. 🔑 Usuarios",
            "5. 📤 Exportaciones",
            "0. 🚪 Cerrar sesión"
        };

        while (true) {
            String sel = (String) JOptionPane.showInputDialog(
                    null,
                    "=== 🏨 HotelNova ===\n" +
                    "Usuario: " + usuarioActual.getUsername() +
                    " | Rol: " + usuarioActual.getRol(),
                    "Menú Principal",
                    JOptionPane.PLAIN_MESSAGE,
                    null, opciones, opciones[0]);

            if (sel == null || sel.startsWith("0")) {
                int confirm = JOptionPane.showConfirmDialog(null,
                        "¿Desea cerrar sesión?",
                        "Confirmar", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    logger.info("MenuPrincipal",
                                "Sesión cerrada: " + usuarioActual.getUsername());
                    break;
                }
                continue;
            }

            switch (sel.charAt(0)) {
                case '1' -> habitacionCtrl.mostrarMenu();
                case '2' -> huespedCtrl.mostrarMenu();
                case '3' -> reservaCtrl.mostrarMenu();
                case '4' -> usuarioCtrl.mostrarMenu(usuarioActual);
                case '5' -> mostrarExportaciones();
            }
        }
    }

    private void mostrarExportaciones() {
        String[] opciones = {
            "1. Exportar habitaciones (CSV)",
            "2. Exportar reservas activas (CSV)",
            "3. Exportar todo",
            "0. Volver"
        };

        String sel = (String) JOptionPane.showInputDialog(null,
                "📤 Módulo de Exportaciones",
                "HotelNova - Exportar",
                JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);

        if (sel == null || sel.startsWith("0")) return;

        try {
            switch (sel.charAt(0)) {
                case '1' -> {
                    String path = exportService.exportarHabitaciones();
                    JOptionPane.showMessageDialog(null,
                            "✅ Exportado: " + path,
                            "Exportación exitosa", JOptionPane.INFORMATION_MESSAGE);
                }
                case '2' -> {
                    String path = exportService.exportarReservasActivas();
                    JOptionPane.showMessageDialog(null,
                            "✅ Exportado: " + path,
                            "Exportación exitosa", JOptionPane.INFORMATION_MESSAGE);
                }
                case '3' -> {
                    String p1 = exportService.exportarHabitaciones();
                    String p2 = exportService.exportarReservasActivas();
                    JOptionPane.showMessageDialog(null,
                            "✅ Exportaciones completadas:\n  - " + p1 + "\n  - " + p2,
                            "Exportación exitosa", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (RuntimeException e) {
            logger.error("MenuPrincipal.exportar", e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "❌ Error en exportación: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}