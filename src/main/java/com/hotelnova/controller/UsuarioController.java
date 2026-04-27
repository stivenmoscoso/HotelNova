package com.hotelnova.controller;

import com.hotelnova.exception.HotelNovaException;
import com.hotelnova.model.Usuario;
import com.hotelnova.model.enums.RolUsuario;
import com.hotelnova.service.UsuarioService;
import com.hotelnova.ui.TableHelper;
import com.hotelnova.util.AppLogger;
import com.hotelnova.util.PasswordUtil;

import javax.swing.*;
import java.util.List;
import java.util.Optional;

public class UsuarioController {

    private final UsuarioService service = new UsuarioService();
    private final AppLogger logger = AppLogger.getInstance();

    public void mostrarMenu(Usuario usuarioActual) {
        // Solo ADMIN puede gestionar usuarios
        if (usuarioActual.getRol() != RolUsuario.ADMIN) {
            JOptionPane.showMessageDialog(null,
                    "⛔ Acceso denegado. Solo administradores pueden gestionar usuarios.",
                    "Sin permisos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] opciones = {
            "1. Crear usuario",
            "2. Listar usuarios",
            "3. Cambiar contraseña",
            "4. Activar / Desactivar usuario",
            "5. Eliminar usuario",
            "0. Volver"
        };

        while (true) {
            String sel = (String) JOptionPane.showInputDialog(null,
                    "🔑 Módulo de Usuarios (ADMIN)",
                    "HotelNova - Usuarios",
                    JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);

            if (sel == null || sel.startsWith("0")) break;

            switch (sel.charAt(0)) {
                case '1' -> crear();
                case '2' -> listar();
                case '3' -> cambiarPassword();
                case '4' -> toggleActivo();
                case '5' -> eliminar();
            }
        }
    }

    private void crear() {
        try {
            JTextField userField = new JTextField(15);
            JPasswordField passField = new JPasswordField(15);
            String[] roles = {"RECEPCIONISTA", "ADMIN"};
            JComboBox<String> rolBox = new JComboBox<>(roles);

            Object[] form = {
                "Username:", userField,
                "Contraseña:", passField,
                "Rol:", rolBox
            };

            int res = JOptionPane.showConfirmDialog(null, form,
                    "Crear Usuario", JOptionPane.OK_CANCEL_OPTION);
            if (res != JOptionPane.OK_OPTION) return;

            String username = userField.getText().trim();
            String password = new String(passField.getPassword());
            RolUsuario rol = RolUsuario.valueOf((String) rolBox.getSelectedItem());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "⚠️ Username y contraseña son obligatorios.",
                        "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Usuario u = service.crearUsuario(username, password, rol);
            JOptionPane.showMessageDialog(null,
                    "✅ Usuario '" + username + "' creado (ID: " + u.getId() + ")",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);

        } catch (HotelNovaException e) {
            logger.error("UsuarioController.crear", e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "❌ " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void listar() {
        List<Usuario> lista = service.listarTodos();
        JOptionPane.showMessageDialog(null,
                new JTextArea(TableHelper.usuariosTabla(lista)),
                "📋 Usuarios del Sistema",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void cambiarPassword() {
        try {
            String idStr = JOptionPane.showInputDialog(null, "ID del usuario:");
            if (idStr == null) return;
            Long id = Long.parseLong(idStr.trim());

            Optional<Usuario> opt = service.buscarPorId(id);
            if (opt.isEmpty()) {
                JOptionPane.showMessageDialog(null, "❌ Usuario no encontrado.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JPasswordField passField = new JPasswordField(15);
            int res = JOptionPane.showConfirmDialog(null,
                    new Object[]{"Nueva contraseña:", passField},
                    "Cambiar Contraseña", JOptionPane.OK_CANCEL_OPTION);
            if (res != JOptionPane.OK_OPTION) return;

            String newPass = new String(passField.getPassword());
            if (newPass.isEmpty()) {
                JOptionPane.showMessageDialog(null, "⚠️ La contraseña no puede estar vacía.",
                        "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Usuario u = opt.get();
            u.setPasswordHash(PasswordUtil.hashPassword(newPass));
            service.actualizarUsuario(u);

            JOptionPane.showMessageDialog(null,
                    "✅ Contraseña actualizada correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "❌ ID inválido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleActivo() {
        try {
            String idStr = JOptionPane.showInputDialog(null, "ID del usuario:");
            if (idStr == null) return;
            Long id = Long.parseLong(idStr.trim());

            Optional<Usuario> opt = service.buscarPorId(id);
            if (opt.isEmpty()) {
                JOptionPane.showMessageDialog(null, "❌ Usuario no encontrado.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Usuario u = opt.get();
            boolean nuevo = !u.isActivo();
            service.toggleActivo(id, nuevo);

            JOptionPane.showMessageDialog(null,
                    "✅ Usuario '" + u.getUsername() + "' ahora está " +
                    (nuevo ? "[ACTIVO]" : "[INACTIVO]"),
                    "Actualizado", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "❌ ID inválido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        try {
            String idStr = JOptionPane.showInputDialog(null, "ID del usuario a eliminar:");
            if (idStr == null) return;
            Long id = Long.parseLong(idStr.trim());

            int confirm = JOptionPane.showConfirmDialog(null,
                    "⚠️ ¿Confirma eliminar el usuario con ID " + id + "?",
                    "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            if (service.eliminar(id)) {
                JOptionPane.showMessageDialog(null,
                        "✅ Usuario eliminado.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "❌ ID inválido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}