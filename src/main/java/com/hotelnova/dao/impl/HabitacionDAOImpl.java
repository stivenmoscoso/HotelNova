package com.hotelnova.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.hotelnova.dao.HabitacionDAO;
import com.hotelnova.model.Habitacion;
import com.hotelnova.model.enums.EstadoHabitacion;
import com.hotelnova.model.enums.TipoHabitacion;
import com.hotelnova.util.AppLogger;

import com.hotelnova.util.DatabaseConnection;

public class HabitacionDAOImpl implements HabitacionDAO {

    private final AppLogger logger = AppLogger.getInstance();

    private Habitacion mapRow(ResultSet rs) throws SQLException {
        Habitacion h = new Habitacion();
        h.setId(rs.getLong("id"));
        h.setNumero(rs.getString("numero"));
        h.setTipo(TipoHabitacion.valueOf(rs.getString("tipo")));
        h.setCapacidad(rs.getInt("capacidad"));
        h.setPrecioPorNoche(rs.getBigDecimal("precio_por_noche"));
        h.setEstado(EstadoHabitacion.valueOf(rs.getString("estado")));
        h.setActiva(rs.getBoolean("is_activa"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) h.setCreatedAt(ts.toLocalDateTime());
        return h;
    }

    @Override
    public Habitacion save(Habitacion h) {
        // ✅ PostgreSQL: cast explícito con ::tipo_habitacion y ::estado_habitacion
        String sql = """
                INSERT INTO habitaciones
                    (numero, tipo, capacidad, precio_por_noche, estado, is_activa)
                VALUES (?, ?::tipo_habitacion, ?, ?, ?::estado_habitacion, ?)
                RETURNING id
                """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, h.getNumero());
            ps.setString(2, h.getTipo().name());
            ps.setInt(3, h.getCapacidad());
            ps.setBigDecimal(4, h.getPrecioPorNoche());
            ps.setString(5, h.getEstado().name());
            ps.setBoolean(6, h.isActiva());

            // ✅ PostgreSQL usa RETURNING en lugar de getGeneratedKeys separado
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) h.setId(rs.getLong("id"));
            }

            logger.httpLog("POST", "/habitaciones", 201,
                           "Creada habitación: " + h.getNumero());

        } catch (SQLException e) {
            logger.error("HabitacionDAO.save", e.getMessage());
            throw new RuntimeException("Error al guardar habitación: " + e.getMessage(), e);
        }
        return h;
    }

    @Override
    public Optional<Habitacion> findById(Long id) {
        String sql = "SELECT * FROM habitaciones WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
            logger.httpLog("GET", "/habitaciones/" + id, 200, "OK");
        } catch (SQLException e) {
            logger.error("HabitacionDAO.findById", e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Optional<Habitacion> findByNumero(String numero) {
        String sql = "SELECT * FROM habitaciones WHERE numero = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("HabitacionDAO.findByNumero", e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Habitacion> findAll() {
        List<Habitacion> lista = new ArrayList<>();
        String sql = "SELECT * FROM habitaciones ORDER BY numero";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapRow(rs));
            logger.httpLog("GET", "/habitaciones", 200,
                           "Total: " + lista.size());
        } catch (SQLException e) {
            logger.error("HabitacionDAO.findAll", e.getMessage());
        }
        return lista;
    }

    @Override
    public List<Habitacion> findByTipo(TipoHabitacion tipo) {
        // ✅ Cast explícito al tipo ENUM de PostgreSQL
        String sql = "SELECT * FROM habitaciones WHERE tipo = ?::tipo_habitacion ORDER BY numero";
        List<Habitacion> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipo.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("HabitacionDAO.findByTipo", e.getMessage());
        }
        return lista;
    }

    @Override
    public List<Habitacion> findByEstado(EstadoHabitacion estado) {
        String sql = "SELECT * FROM habitaciones WHERE estado = ?::estado_habitacion ORDER BY numero";
        List<Habitacion> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("HabitacionDAO.findByEstado", e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean update(Habitacion h) {
        String sql = """
                UPDATE habitaciones
                SET numero           = ?,
                    tipo             = ?::tipo_habitacion,
                    capacidad        = ?,
                    precio_por_noche = ?,
                    estado           = ?::estado_habitacion,
                    is_activa        = ?
                WHERE id = ?
                """;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, h.getNumero());
            ps.setString(2, h.getTipo().name());
            ps.setInt(3, h.getCapacidad());
            ps.setBigDecimal(4, h.getPrecioPorNoche());
            ps.setString(5, h.getEstado().name());
            ps.setBoolean(6, h.isActiva());
            ps.setLong(7, h.getId());
            boolean ok = ps.executeUpdate() > 0;
            logger.httpLog("PATCH", "/habitaciones/" + h.getId(), 200,
                           "Actualizada: " + h.getNumero());
            return ok;
        } catch (SQLException e) {
            logger.error("HabitacionDAO.update", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateEstado(Long id, EstadoHabitacion estado) {
        String sql = "UPDATE habitaciones SET estado = ?::estado_habitacion WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("HabitacionDAO.updateEstado", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean toggleActiva(Long id, boolean activa) {
        String sql = "UPDATE habitaciones SET is_activa = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, activa);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("HabitacionDAO.toggleActiva", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean existsByNumero(String numero) {
        String sql = "SELECT COUNT(*) FROM habitaciones WHERE numero = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("HabitacionDAO.existsByNumero", e.getMessage());
        }
        return false;
    }
}
