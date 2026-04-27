package com.hotelnova.controller;

import com.hotelnova.exception.HotelNovaException;
import com.hotelnova.model.Huesped;
import com.hotelnova.service.HuespedService;
import com.hotelnova.ui.TableHelper;
import com.hotelnova.util.AppLogger;

import javax.swing.*;
import java.util.List;
import java.util.Optional;

public class HuespedController {

    private final HuespedService service = new HuespedService();
    private final AppLogger logger = AppLogger.getInstance();

    public void mostrarMenu() {
        String[] opciones = {
            "1. Registrar huésped",
            "2. Editar huésped",
            "3. Listar todos",
            "4. Listar activos",
            "5. Activar / Desactivar huésped",
            "0. Volver"
        };

        while (true) {
            String sel = (String) JOptionPane.showInputDialog(null,
                    "👤 Módulo de Huéspedes", "HotelNova - Huéspedes",
                    JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);

            if (sel == null || sel.startsWith("0")) break;

            switch (sel.charAt(0)) {
                case '1' -> registrar();
                case '2' -> editar();
                case '3' -> listarTodos();
                case '4' -> listarActivos();
                case '5' -> toggleActivo();
            }
        }
    }

    private void registrar() {
        try {
            JTextField nombreField = new JTextField(15);
            JTextField apellidoField = new JTextField(15);
            JTextField emailField = new JTextField(20);
            JTextField telefonoField = new JTextField(12);
            JTextField docField = new JTextField(12);

            Object[] form = {
                "Nombre:", nombreField,
                "Apellido:", apellidoField,
                "Email:", emailField,
                "Teléfono:", telefonoField,
                "Documento:", docField
            };

            int res = JOptionPane.showConfirmDialog(null, form,
                    "Registrar Huésped", JOptionPane.OK_CANCEL_OPTION);
            if (res != JOptionPane.OK_OPTION) return;

            Huesped h = new Huesped(
                    nombreField.getText().trim(),
                    apellidoField.getText().trim(),
                    emailField.getText().trim(),
                    telefonoField.getText().trim(),
                    docField.getText().trim()
            );

            service.registrarHuesped(h);
            JOptionPane.showMessageDialog(null,
                    "✅ Huésped registrado exitosamente (ID: " + h.getId() + ")",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);

        } catch (HotelNovaException e) {
            logger.error("HuespedController.registrar", e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "❌ " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editar() {
        try {
            String idStr = JOptionPane.showInputDialog(null,
                    "ID del huésped a editar:");
            if (idStr == null) return;

            Long id = Long.parseLong(idStr.trim());
            Optional<Huesped> opt = service.buscarPorId(id);

            if (opt.isEmpty()) {
                JOptionPane.showMessageDialog(null, "❌ Huésped no encontrado.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Huesped h = opt.get();
            JTextField nombreField = new JTextField(h.getNombre(), 15);
            JTextField apellidoField = new JTextField(h.getApellido(), 15);
            JTextField emailField = new JTextField(h.getEmail(), 20);
            JTextField telefonoField = new JTextField(h.getTelefono(), 12);
            JTextField docField = new JTextField(h.getDocumento(), 12);

            Object[] form = {
                "Nombre:", nombreField,
                "Apellido:", apellidoField,
                "Email:", emailField,
                "Teléfono:", telefonoField,
                "Documento:", docField
            };

            int res = JOptionPane.showConfirmDialog(null, form,
                    "Editar Huésped", JOptionPane.OK_CANCEL_OPTION);
            if (res != JOptionPane.OK_OPTION) return;

            h.setNombre(nombreField.getText().trim());
            h.setApellido(apellidoField.getText().trim());
            h.setEmail(emailField.getText().trim());
            h.setTelefono(telefonoField.getText().trim());
            h.setDocumento(docField.getText().trim());

            if (service.actualizarHuesped(h)) {
                JOptionPane.showMessageDialog(null, "✅ Huésped actualizado.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "❌ ID inválido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void listarTodos() {
        List<Huesped> lista = service.listarTodos();
        JOptionPane.showMessageDialog(null,
                new JTextArea(TableHelper.huespedesTabla(lista)),
                "📋 Todos los Huéspedes",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void listarActivos() {
        List<Huesped> lista = service.listarActivos();
        JOptionPane.showMessageDialog(null,
                new JTextArea(TableHelper.huespedesTabla(lista)),
                "📋 Huéspedes Activos",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void toggleActivo() {
        try {
            String idStr = JOptionPane.showInputDialog(null,
                    "ID del huésped a activar/desactivar:");
            if (idStr == null) return;

            Long id = Long.parseLong(idStr.trim());
            Optional<Huesped> opt = service.buscarPorId(id);

            if (opt.isEmpty()) {
                JOptionPane.showMessageDialog(null, "❌ Huésped no encontrado.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Huesped h = opt.get();
            boolean nuevo = !h.isActivo();
            service.toggleActivo(id, nuevo);

            JOptionPane.showMessageDialog(null,
                    "✅ " + h.getNombreCompleto() + " ahora está " +
                    (nuevo ? "[ACTIVO]" : "[INACTIVO]"),
                    "Actualizado", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "❌ ID inválido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}