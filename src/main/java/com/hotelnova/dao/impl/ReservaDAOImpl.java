package com.hotelnova.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.hotelnova.dao.ReservaDAO;
import com.hotelnova.model.Reserva;
import com.hotelnova.model.enums.EstadoReserva;
import com.hotelnova.util.AppLogger;

import com.hotelnova.util.DatabaseConnection;

public class ReservaDAOImpl implements ReservaDAO {

    private final AppLogger logger = AppLogger.getInstance();

    private Reserva mapRow(ResultSet rs) throws SQLException {
        Reserva r = new Reserva();
        r.setId(rs.getLong("id"));
        r.setHabitacionId(rs.getLong("habitacion_id"));
        r.setHuespedId(rs.getLong("huesped_id"));
        r.setFechaCheckin(rs.getDate("fecha_checkin").toLocalDate());
        r.setFechaCheckout(rs.getDate("fecha_checkout").toLocalDate());
        r.setEstado(EstadoReserva.valueOf(rs.getString("estado")));
        r.setCostoTotal(rs.getBigDecimal("costo_total"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) r.setCreatedAt(ts.toLocalDateTime());
        return r;
    }

    @Override
    public Reserva save(Reserva reserva, Connection conn) throws SQLException {
        // ✅ RETURNING id — idioma PostgreSQL
        String sql = """
                INSERT INTO reservas
                    (habitacion_id, huesped_id, fecha_checkin, fecha_checkout, estado)
                VALUES (?, ?, ?, ?, ?::estado_reserva)
                RETURNING id
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, reserva.getHabitacionId());
            ps.setLong(2, reserva.getHuespedId());
            ps.setDate(3, Date.valueOf(reserva.getFechaCheckin()));
            ps.setDate(4, Date.valueOf(reserva.getFechaCheckout()));
            ps.setString(5, reserva.getEstado().name());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) reserva.setId(rs.getLong("id"));
            }

            logger.httpLog("POST", "/reservas", 201,
                           "Reserva creada ID: " + reserva.getId());
        }
        return reserva;
    }

    @Override
    public Optional<Reserva> findById(Long id) {
        String sql = "SELECT * FROM reservas WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("ReservaDAO.findById", e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Reserva> findAll() {
        List<Reserva> lista = new ArrayList<>();
        String sql = "SELECT * FROM reservas ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapRow(rs));
            logger.httpLog("GET", "/reservas", 200, "Total: " + lista.size());
        } catch (SQLException e) {
            logger.error("ReservaDAO.findAll", e.getMessage());
        }
        return lista;
    }

    @Override
    public List<Reserva> findActivas() {
        List<Reserva> lista = new ArrayList<>();
        String sql = """
                SELECT * FROM reservas
                WHERE estado = 'ACTIVA'::estado_reserva
                ORDER BY fecha_checkin
                """;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapRow(rs));
        } catch (SQLException e) {
            logger.error("ReservaDAO.findActivas", e.getMessage());
        }
        return lista;
    }

    @Override
    public List<Reserva> findByHuesped(Long huespedId) {
        List<Reserva> lista = new ArrayList<>();
        String sql = """
                SELECT * FROM reservas
                WHERE huesped_id = ?
                ORDER BY fecha_checkin DESC
                """;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, huespedId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("ReservaDAO.findByHuesped", e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean existeSolapamiento(Long habitacionId, LocalDate checkin,
                                      LocalDate checkout, Long excludeId) {
        /*
         * Detección de solapamiento de rangos de fechas:
         *   Reserva existente solapa si:
         *     existing.checkin  < nueva.checkout
         *   AND
         *     existing.checkout > nueva.checkin
         */
        String sql = """
                SELECT COUNT(*) FROM reservas
                WHERE habitacion_id = ?
                  AND estado        = 'ACTIVA'::estado_reserva
                  AND id            != ?
                  AND fecha_checkin  < ?
                  AND fecha_checkout > ?
                """;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, habitacionId);
            ps.setLong(2, excludeId != null ? excludeId : -1L);
            ps.setDate(3, Date.valueOf(checkout));
            ps.setDate(4, Date.valueOf(checkin));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("ReservaDAO.existeSolapamiento", e.getMessage());
        }
        return false;
    }

    @Override
    public boolean updateEstado(Long id, EstadoReserva estado,
                                BigDecimal costoTotal, Connection conn) throws SQLException {
        String sql = """
                UPDATE reservas
                SET estado      = ?::estado_reserva,
                    costo_total = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            ps.setBigDecimal(2, costoTotal);
            ps.setLong(3, id);
            boolean ok = ps.executeUpdate() > 0;
            logger.httpLog("PATCH", "/reservas/" + id, 200,
                           "Estado → " + estado.name());
            return ok;
        }
    }
}
