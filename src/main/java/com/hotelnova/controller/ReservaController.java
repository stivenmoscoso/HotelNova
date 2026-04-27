package com.hotelnova.controller;

import com.hotelnova.exception.HotelNovaException;
import com.hotelnova.model.Reserva;
import com.hotelnova.service.ExportService;
import com.hotelnova.service.HabitacionService;
import com.hotelnova.service.ReservaService;
import com.hotelnova.ui.TableHelper;
import com.hotelnova.util.AppLogger;

import javax.swing.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ReservaController {

    private final ReservaService reservaService = new ReservaService();
    private final AppLogger logger = AppLogger.getInstance();

    public void mostrarMenu() {
        String[] opciones = {
            "1. Realizar Check-in (nueva reserva)",
            "2. Realizar Check-out",
            "3. Listar todas las reservas",
            "4. Listar reservas activas",
            "5. Reservas por huésped",
            "0. Volver"
        };

        while (true) {
            String sel = (String) JOptionPane.showInputDialog(null,
                    "📅 Módulo de Reservas",
                    "HotelNova - Reservas",
                    JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);

            if (sel == null || sel.startsWith("0")) break;

            switch (sel.charAt(0)) {
                case '1' -> realizarCheckin();
                case '2' -> realizarCheckout();
                case '3' -> listarTodas();
                case '4' -> listarActivas();
                case '5' -> reservasPorHuesped();
            }
        }
    }

    private void realizarCheckin() {
        try {
            JTextField habIdField = new JTextField(8);
            JTextField hueIdField = new JTextField(8);
            LocalDate checkinDefault = LocalDate.now().plusDays(1);
            LocalDate checkoutDefault = LocalDate.now().plusDays(5);
            JTextField checkinField = new JTextField(checkinDefault.toString(), 12);
            JTextField checkoutField = new JTextField(checkoutDefault.toString(), 12);

            Object[] form = {
                "ID Habitación:", habIdField,
                "ID Huésped:", hueIdField,
                "Fecha Check-in (yyyy-MM-dd):", checkinField,
                "Fecha Check-out (yyyy-MM-dd):", checkoutField
            };

            int res = JOptionPane.showConfirmDialog(null, form,
                    "Check-in - Nueva Reserva", JOptionPane.OK_CANCEL_OPTION);
            if (res != JOptionPane.OK_OPTION) return;

            Long habId = Long.parseLong(habIdField.getText().trim());
            Long hueId = Long.parseLong(hueIdField.getText().trim());
            LocalDate checkin = LocalDate.parse(checkinField.getText().trim());
            LocalDate checkout = LocalDate.parse(checkoutField.getText().trim());

            Reserva reserva = reservaService.realizarCheckin(
                    habId, hueId, checkin, checkout);

            JOptionPane.showMessageDialog(null,
                    String.format("✅ Check-in realizado exitosamente!\n" +
                                  "   Reserva ID: %d\n" +
                                  "   Habitación: %d\n" +
                                  "   Huésped: %d\n" +
                                  "   Check-in: %s\n" +
                                  "   Check-out: %s",
                            reserva.getId(), habId, hueId, checkin, checkout),
                    "Check-in Exitoso", JOptionPane.INFORMATION_MESSAGE);

        } catch (HotelNovaException e) {
            logger.error("ReservaController.checkin", e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "❌ " + e.getMessage(), "Error de Reserva",
                    JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException | DateTimeParseException e) {
            JOptionPane.showMessageDialog(null,
                    "❌ Datos inválidos. Verifique IDs y formato de fechas (yyyy-MM-dd).",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void realizarCheckout() {
        try {
            String reservaIdStr = JOptionPane.showInputDialog(null,
                    "ID de la reserva para Check-out:");
            if (reservaIdStr == null) return;

            Long reservaId = Long.parseLong(reservaIdStr.trim());
            BigDecimal total = reservaService.realizarCheckout(reservaId);

            JOptionPane.showMessageDialog(null,
                    String.format("✅ Check-out realizado!\n" +
                                  "   Reserva ID: %d\n" +
                                  "   💰 Total a pagar: $%s (IVA incluido)",
                            reservaId, total.toPlainString()),
                    "Check-out Exitoso", JOptionPane.INFORMATION_MESSAGE);

        } catch (HotelNovaException e) {
            logger.error("ReservaController.checkout", e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "❌ " + e.getMessage(), "Error de Checkout",
                    JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "❌ ID inválido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void listarTodas() {
        List<Reserva> lista = reservaService.listarTodas();
        JOptionPane.showMessageDialog(null,
                new JTextArea(TableHelper.reservasTabla(lista)),
                "📋 Todas las Reservas (" + lista.size() + ")",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void listarActivas() {
        List<Reserva> lista = reservaService.listarActivas();
        JOptionPane.showMessageDialog(null,
                new JTextArea(TableHelper.reservasTabla(lista)),
                "📋 Reservas Activas (" + lista.size() + ")",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void reservasPorHuesped() {
        try {
            String idStr = JOptionPane.showInputDialog(null, "ID del huésped:");
            if (idStr == null) return;
            Long huespedId = Long.parseLong(idStr.trim());
            List<Reserva> lista = reservaService.listarPorHuesped(huespedId);
            JOptionPane.showMessageDialog(null,
                    new JTextArea(TableHelper.reservasTabla(lista)),
                    "📋 Reservas del Huésped " + huespedId,
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "❌ ID inválido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
