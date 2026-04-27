package com.hotelnova.service;

import com.hotelnova.dao.UsuarioDAO;
import com.hotelnova.dao.impl.UsuarioDAOImpl;
import com.hotelnova.exception.HotelNovaException;
import com.hotelnova.model.Usuario;
import com.hotelnova.model.enums.RolUsuario;
import com.hotelnova.util.AppLogger;
import com.hotelnova.util.PasswordUtil;

import java.util.List;
import java.util.Optional;

public class UsuarioService {

    private final UsuarioDAO usuarioDAO;
    private final AppLogger logger = AppLogger.getInstance();

    public UsuarioService() {
        this.usuarioDAO = new UsuarioDAOImpl();
    }

    public UsuarioService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public Optional<Usuario> login(String username, String password) {
        logger.httpLog("POST", "/auth/login", 200, "Intento de login: " + username);

        Optional<Usuario> optUsuario = usuarioDAO.findByUsername(username);
        if (optUsuario.isEmpty()) {
            logger.warn("UsuarioService.login", "Usuario no encontrado: " + username);
            return Optional.empty();
        }

        Usuario usuario = optUsuario.get();
        if (!usuario.isActivo()) {
            logger.warn("UsuarioService.login", "Usuario inactivo: " + username);
            return Optional.empty();
        }

        if (!PasswordUtil.verifyPassword(password, usuario.getPasswordHash())) {
            logger.warn("UsuarioService.login", "Contraseña incorrecta para: " + username);
            return Optional.empty();
        }

        logger.httpLog("POST", "/auth/login", 200, "Login exitoso: " + username);
        return Optional.of(usuario);
    }

    public Usuario crearUsuario(String username, String password, RolUsuario rol) {
        if (usuarioDAO.findByUsername(username).isPresent()) {
            throw new HotelNovaException("USR-001",
                    "El username ya está en uso: " + username);
        }
        String hash = PasswordUtil.hashPassword(password);
        Usuario usuario = new Usuario(username, hash, rol);
        return usuarioDAO.save(usuario);
    }

    public List<Usuario> listarTodos() {
        return usuarioDAO.findAll();
    }

    public boolean actualizarUsuario(Usuario usuario) {
        return usuarioDAO.update(usuario);
    }

    public boolean toggleActivo(Long id, boolean activo) {
        return usuarioDAO.toggleActivo(id, activo);
    }

    public boolean eliminar(Long id) {
        return usuarioDAO.delete(id);
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioDAO.findById(id);
    }
}