package com.hotelnova.dao.impl;

import com.hotelnova.dao.HuespedDAO;
import com.hotelnova.model.Huesped;
import com.hotelnova.util.AppLogger;
import com.hotelnova.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HuespedDAOImpl implements HuespedDAO {

    private final AppLogger logger = AppLogger.getInstance();

    private Huesped mapRow(ResultSet rs) throws SQLException {
        Huesped h = new Huesped();
        h.setId(rs.getLong("id"));
        h.setNombre(rs.getString("nombre"));
        h.setApellido(rs.getString("apellido"));
        h.setEmail(rs.getString("email"));
        h.setTelefono(rs.getString("telefono"));
        h.setDocumento(rs.getString("documento"));
        h.setActivo(rs.getBoolean("is_activo"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) h.setCreatedAt(ts.toLocalDateTime());
        return h;
    }

    @Override
    public Huesped save(Huesped h) {
        // ✅ RETURNING id para PostgreSQL
        String sql = """
                INSERT INTO huespedes
                    (nombre, apellido, email, telefono, documento, is_activo)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, h.getNombre());
            ps.setString(2, h.getApellido());
            ps.setString(3, h.getEmail());
            ps.setString(4, h.getTelefono());
            ps.setString(5, h.getDocumento());
            ps.setBoolean(6, h.isActivo());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) h.setId(rs.getLong("id"));
            }
            logger.httpLog("POST", "/huespedes", 201,
                           "Creado: " + h.getNombreCompleto());
        } catch (SQLException e) {
            logger.error("HuespedDAO.save", e.getMessage());
            throw new RuntimeException("Error al guardar huésped: " + e.getMessage(), e);
        }
        return h;
    }

    @Override
    public Optional<Huesped> findById(Long id) {
        String sql = "SELECT * FROM huespedes WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("HuespedDAO.findById", e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Optional<Huesped> findByDocumento(String documento) {
        String sql = "SELECT * FROM huespedes WHERE documento = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("HuespedDAO.findByDocumento", e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Huesped> findAll() {
        List<Huesped> lista = new ArrayList<>();
        String sql = "SELECT * FROM huespedes ORDER BY apellido, nombre";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapRow(rs));
            logger.httpLog("GET", "/huespedes", 200, "Total: " + lista.size());
        } catch (SQLException e) {
            logger.error("HuespedDAO.findAll", e.getMessage());
        }
        return lista;
    }

    @Override
    public List<Huesped> findActivos() {
        List<Huesped> lista = new ArrayList<>();
        String sql = "SELECT * FROM huespedes WHERE is_activo = TRUE ORDER BY apellido";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapRow(rs));
        } catch (SQLException e) {
            logger.error("HuespedDAO.findActivos", e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean update(Huesped h) {
        String sql = """
                UPDATE huespedes
                SET nombre    = ?,
                    apellido  = ?,
                    email     = ?,
                    telefono  = ?,
                    documento = ?
                WHERE id = ?
                """;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, h.getNombre());
            ps.setString(2, h.getApellido());
            ps.setString(3, h.getEmail());
            ps.setString(4, h.getTelefono());
            ps.setString(5, h.getDocumento());
            ps.setLong(6, h.getId());
            boolean ok = ps.executeUpdate() > 0;
            logger.httpLog("PATCH", "/huespedes/" + h.getId(), 200, "Actualizado");
            return ok;
        } catch (SQLException e) {
            logger.error("HuespedDAO.update", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean toggleActivo(Long id, boolean activo) {
        String sql = "UPDATE huespedes SET is_activo = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setLong(2, id);
            boolean ok = ps.executeUpdate() > 0;
            logger.httpLog("PATCH", "/huespedes/" + id + "/toggle",
                           200, "activo=" + activo);
            return ok;
        } catch (SQLException e) {
            logger.error("HuespedDAO.toggleActivo", e.getMessage());
            return false;
        }
    }
}