package com.hotelnova.dao.impl;

import com.hotelnova.dao.UsuarioDAO;
import com.hotelnova.model.Usuario;
import com.hotelnova.model.enums.RolUsuario;
import com.hotelnova.util.AppLogger;
import com.hotelnova.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioDAOImpl implements UsuarioDAO {

    private final AppLogger logger = AppLogger.getInstance();

    private Usuario mapRow(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRol(RolUsuario.valueOf(rs.getString("rol")));
        u.setActivo(rs.getBoolean("is_activo"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) u.setCreatedAt(ts.toLocalDateTime());
        return u;
    }

    @Override
    public Usuario save(Usuario u) {
        String sql = """
                INSERT INTO usuarios (username, password_hash, rol, is_activo)
                VALUES (?, ?, ?::rol_usuario, ?)
                RETURNING id
                """;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getRol().name());
            ps.setBoolean(4, u.isActivo());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) u.setId(rs.getLong("id"));
            }
            logger.httpLog("POST", "/usuarios", 201,
                           "Usuario creado: " + u.getUsername());
        } catch (SQLException e) {
            logger.error("UsuarioDAO.save", e.getMessage());
            throw new RuntimeException("Error al guardar usuario: " + e.getMessage(), e);
        }
        return u;
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        String sql = "SELECT * FROM usuarios WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("UsuarioDAO.findById", e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Optional<Usuario> findByUsername(String username) {
        String sql = "SELECT * FROM usuarios WHERE username = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("UsuarioDAO.findByUsername", e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Usuario> findAll() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY username";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapRow(rs));
            logger.httpLog("GET", "/usuarios", 200, "Total: " + lista.size());
        } catch (SQLException e) {
            logger.error("UsuarioDAO.findAll", e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean update(Usuario u) {
        String sql = """
                UPDATE usuarios
                SET username      = ?,
                    password_hash = ?,
                    rol           = ?::rol_usuario
                WHERE id = ?
                """;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getRol().name());
            ps.setLong(4, u.getId());
            boolean ok = ps.executeUpdate() > 0;
            logger.httpLog("PATCH", "/usuarios/" + u.getId(), 200, "Actualizado");
            return ok;
        } catch (SQLException e) {
            logger.error("UsuarioDAO.update", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean toggleActivo(Long id, boolean activo) {
        String sql = "UPDATE usuarios SET is_activo = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("UsuarioDAO.toggleActivo", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            boolean ok = ps.executeUpdate() > 0;
            logger.httpLog("DELETE", "/usuarios/" + id, 200, "Eliminado");
            return ok;
        } catch (SQLException e) {
            logger.error("UsuarioDAO.delete", e.getMessage());
            return false;
        }
    }
}