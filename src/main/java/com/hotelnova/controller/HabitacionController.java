package com.hotelnova.controller;

import com.hotelnova.exception.HabitacionDuplicadaException;
import com.hotelnova.exception.HotelNovaException;
import com.hotelnova.model.Habitacion;
import com.hotelnova.model.enums.EstadoHabitacion;
import com.hotelnova.model.enums.TipoHabitacion;
import com.hotelnova.service.HabitacionService;
import com.hotelnova.ui.TableHelper;
import com.hotelnova.util.AppLogger;

import javax.swing.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class HabitacionController {

    private final HabitacionService service = new HabitacionService();
    private final AppLogger logger = AppLogger.getInstance();

    public void mostrarMenu() {
        String[] opciones = {
            "1. Registrar habitación",
            "2. Editar habitación",
            "3. Listar todas",
            "4. Filtrar por tipo",
            "5. Filtrar por estado",
            "6. Activar / Desactivar habitación",
            "0. Volver"
        };

        while (true) {
            String seleccion = (String) JOptionPane.showInputDialog(
                    null,
                    "🛏 Módulo de Habitaciones",
                    "HotelNova - Habitaciones",
                    JOptionPane.PLAIN_MESSAGE,
                    null, opciones, opciones[0]);

            if (seleccion == null || seleccion.startsWith("0")) break;

            switch (seleccion.charAt(0)) {
                case '1' -> registrar();
                case '2' -> editar();
                case '3' -> listarTodas();
                case '4' -> filtrarPorTipo();
                case '5' -> filtrarPorEstado();
                case '6' -> toggleActiva();
            }
        }
    }

    private void registrar() {
        try {
            JTextField numField = new JTextField(10);
            String[] tipos = {"SIMPLE", "DOBLE", "SUITE", "FAMILIAR"};
            JComboBox<String> tipoBox = new JComboBox<>(tipos);
            JTextField capField = new JTextField("2", 5);
            JTextField precioField = new JTextField("150000", 10);

            Object[] form = {
                "Número de habitación:", numField,
                "Tipo:", tipoBox,
                "Capacidad:", capField,
                "Precio por noche ($):", precioField
            };

            int res = JOptionPane.showConfirmDialog(null, form,
                    "Registrar Habitación", JOptionPane.OK_CANCEL_OPTION);
            if (res != JOptionPane.OK_OPTION) return;

            String numero = numField.getText().trim();
            TipoHabitacion tipo = TipoHabitacion.valueOf((String) tipoBox.getSelectedItem());
            int capacidad = Integer.parseInt(capField.getText().trim());
            BigDecimal precio = new BigDecimal(precioField.getText().trim());

            if (numero.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "⚠️ El número de habitación es obligatorio.",
                        "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Habitacion h = new Habitacion(numero, tipo, capacidad, precio);
            service.registrarHabitacion(h);

            JOptionPane.showMessageDialog(null,
                    "✅ Habitación " + numero + " registrada exitosamente (ID: " + h.getId() + ")",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);

        } catch (HabitacionDuplicadaException e) {
            logger.error("HabitacionController.registrar", e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "❌ " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null,
                    "❌ Capacidad y precio deben ser números válidos.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (HotelNovaException e) {
            logger.error("HabitacionController.registrar", e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "❌ " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editar() {
        try {
            String idStr = JOptionPane.showInputDialog(null,
                    "Ingrese el ID de la habitación a editar:");
            if (idStr == null || idStr.trim().isEmpty()) return;

            Long id = Long.parseLong(idStr.trim());
            Optional<Habitacion> optH = service.buscarPorId(id);

            if (optH.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "❌ No se encontró habitación con ID: " + id,
                        "No encontrado", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Habitacion h = optH.get();
            JTextField numField = new JTextField(h.getNumero(), 10);
            String[] tipos = {"SIMPLE", "DOBLE", "SUITE", "FAMILIAR"};
            JComboBox<String> tipoBox = new JComboBox<>(tipos);
            tipoBox.setSelectedItem(h.getTipo().name());
            JTextField capField = new JTextField(String.valueOf(h.getCapacidad()), 5);
            JTextField precioField = new JTextField(
                    h.getPrecioPorNoche().toPlainString(), 10);

            Object[] form = {
                "Número:", numField,
                "Tipo:", tipoBox,
                "Capacidad:", capField,
                "Precio por noche:", precioField
            };

            int res = JOptionPane.showConfirmDialog(null, form,
                    "Editar Habitación #" + h.getNumero(),
                    JOptionPane.OK_CANCEL_OPTION);
            if (res != JOptionPane.OK_OPTION) return;

            h.setNumero(numField.getText().trim());
            h.setTipo(TipoHabitacion.valueOf((String) tipoBox.getSelectedItem()));
            h.setCapacidad(Integer.parseInt(capField.getText().trim()));
            h.setPrecioPorNoche(new BigDecimal(precioField.getText().trim()));

            if (service.actualizarHabitacion(h)) {
                JOptionPane.showMessageDialog(null,
                        "✅ Habitación actualizada correctamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (HotelNovaException e) {
            logger.error("HabitacionController.editar", e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "❌ " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null,
                    "❌ Valores numéricos inválidos.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void listarTodas() {
        List<Habitacion> lista = service.listarTodas();
        String tabla = TableHelper.habitacionesTabla(lista);
        JOptionPane.showMessageDialog(null,
                new JTextArea(tabla),
                "📋 Listado de Habitaciones (" + lista.size() + " registros)",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void filtrarPorTipo() {
        String[] tipos = {"SIMPLE", "DOBLE", "SUITE", "FAMILIAR"};
        String seleccion = (String) JOptionPane.showInputDialog(null,
                "Seleccione el tipo:", "Filtrar por Tipo",
                JOptionPane.PLAIN_MESSAGE, null, tipos, tipos[0]);
        if (seleccion == null) return;

        List<Habitacion> lista = service.filtrarPorTipo(TipoHabitacion.valueOf(seleccion));
        JOptionPane.showMessageDialog(null,
                new JTextArea(TableHelper.habitacionesTabla(lista)),
                "🔍 Habitaciones tipo " + seleccion,
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void filtrarPorEstado() {
        String[] estados = {"DISPONIBLE", "OCUPADA"};
        String seleccion = (String) JOptionPane.showInputDialog(null,
                "Seleccione el estado:", "Filtrar por Estado",
                JOptionPane.PLAIN_MESSAGE, null, estados, estados[0]);
        if (seleccion == null) return;

        List<Habitacion> lista = service.filtrarPorEstado(
                EstadoHabitacion.valueOf(seleccion));
        JOptionPane.showMessageDialog(null,
                new JTextArea(TableHelper.habitacionesTabla(lista)),
                "🔍 Habitaciones " + seleccion,
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void toggleActiva() {
        try {
            String idStr = JOptionPane.showInputDialog(null,
                    "ID de la habitación a activar/desactivar:");
            if (idStr == null) return;

            Long id = Long.parseLong(idStr.trim());
            Optional<Habitacion> optH = service.buscarPorId(id);

            if (optH.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "❌ Habitación no encontrada.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Habitacion h = optH.get();
            boolean nuevaActiva = !h.isActiva();
            service.toggleActiva(id, nuevaActiva);

            JOptionPane.showMessageDialog(null,
                    "✅ Habitación " + h.getNumero() + " ahora está " +
                    (nuevaActiva ? "[ACTIVA]" : "[INACTIVA]"),
                    "Actualizado", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "❌ ID inválido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}