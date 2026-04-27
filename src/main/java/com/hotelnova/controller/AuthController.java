package com.hotelnova.controller;

import com.hotelnova.model.Usuario;
import com.hotelnova.service.UsuarioService;
import com.hotelnova.util.AppLogger;

import javax.swing.*;
import java.util.Optional;

public class AuthController {

    private final UsuarioService usuarioService;
    private final AppLogger logger = AppLogger.getInstance();

    public AuthController() {
        this.usuarioService = new UsuarioService();
    }

    public Optional<Usuario> mostrarLogin() {
        for (int intentos = 0; intentos < 3; intentos++) {
            JTextField userField = new JTextField(15);
            JPasswordField passField = new JPasswordField(15);

            Object[] panel = {
                "Usuario:", userField,
                "Contraseña:", passField
            };

            int resultado = JOptionPane.showConfirmDialog(
                    null, panel,
                    "🏨 HotelNova - Iniciar Sesión",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (resultado != JOptionPane.OK_OPTION) {
                return Optional.empty();
            }

            String username = userField.getText().trim();
            String password = new String(passField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "⚠️ Usuario y contraseña son obligatorios.",
                        "Advertencia", JOptionPane.WARNING_MESSAGE);
                continue;
            }

            Optional<Usuario> usuario = usuarioService.login(username, password);
            if (usuario.isPresent()) {
                logger.httpLog("POST", "/auth/login", 200,
                               "Login exitoso: " + username);
                JOptionPane.showMessageDialog(null,
                        "✅ Bienvenido, " + username + "!\nRol: " + usuario.get().getRol(),
                        "Acceso concedido", JOptionPane.INFORMATION_MESSAGE);
                return usuario;
            } else {
                JOptionPane.showMessageDialog(null,
                        "❌ Credenciales incorrectas. Intento " + (intentos + 1) + " de 3.",
                        "Error de autenticación", JOptionPane.ERROR_MESSAGE);
            }
        }
        return Optional.empty();
    }
}