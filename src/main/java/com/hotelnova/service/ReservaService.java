package com.hotelnova.service;

import com.hotelnova.config.AppConfig;
import com.hotelnova.dao.HabitacionDAO;
import com.hotelnova.dao.HuespedDAO;
import com.hotelnova.dao.ReservaDAO;
import com.hotelnova.dao.impl.HabitacionDAOImpl;
import com.hotelnova.dao.impl.HuespedDAOImpl;
import com.hotelnova.dao.impl.ReservaDAOImpl;
import com.hotelnova.exception.*;
import com.hotelnova.model.Habitacion;
import com.hotelnova.model.Huesped;
import com.hotelnova.model.Reserva;
import com.hotelnova.model.enums.EstadoHabitacion;
import com.hotelnova.model.enums.EstadoReserva;
import com.hotelnova.util.AppLogger;
import com.hotelnova.util.DatabaseConnection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ReservaService {

    private final ReservaDAO reservaDAO;
    private final HabitacionDAO habitacionDAO;
    private final HuespedDAO huespedDAO;
    private final AppConfig config;
    private final AppLogger logger = AppLogger.getInstance();

    public ReservaService() {
        this.reservaDAO = new ReservaDAOImpl();
        this.habitacionDAO = new HabitacionDAOImpl();
        this.huespedDAO = new HuespedDAOImpl();
        this.config = AppConfig.getInstance();
    }

    public ReservaService(ReservaDAO reservaDAO, HabitacionDAO habitacionDAO,
                          HuespedDAO huespedDAO, AppConfig config) {
        this.reservaDAO = reservaDAO;
        this.habitacionDAO = habitacionDAO;
        this.huespedDAO = huespedDAO;
        this.config = config;
    }

    public Reserva realizarCheckin(Long habitacionId, Long huespedId,
                                   LocalDate fechaCheckin, LocalDate fechaCheckout) {

        // Validar fechas
        if (!fechaCheckin.isBefore(fechaCheckout)) {
            throw new FechaReservaInvalidaException(
                    "La fecha de check-in debe ser anterior al check-out.");
        }
        if (fechaCheckin.isBefore(LocalDate.now())) {
            throw new FechaReservaInvalidaException(
                    "La fecha de check-in no puede ser en el pasado.");
        }

        // Validar habitación
        Habitacion habitacion = habitacionDAO.findById(habitacionId)
                .orElseThrow(() -> new HotelNovaException("HAB-003",
                        "Habitación no encontrada con ID: " + habitacionId));

        if (!habitacion.isActiva()) {
            throw new HotelNovaException("HAB-004",
                    "La habitación no está activa.");
        }

        if (habitacion.getEstado() == EstadoHabitacion.OCUPADA) {
            throw new HabitacionNoDisponibleException(habitacion.getNumero());
        }

        // Validar huésped
        Huesped huesped = huespedDAO.findById(huespedId)
                .orElseThrow(() -> new HotelNovaException("HUE-003",
                        "Huésped no encontrado con ID: " + huespedId));

        if (!huesped.isActivo()) {
            throw new HuespedInactivoException(huespedId);
        }

        // Validar solapamiento
        if (reservaDAO.existeSolapamiento(habitacionId, fechaCheckin, fechaCheckout, null)) {
            throw new ReservaSolapadaException(habitacion.getNumero());
        }

        // Transacción: insertar reserva + actualizar habitación
        Reserva reserva = new Reserva(habitacionId, huespedId, fechaCheckin, fechaCheckout);

        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try {
                reservaDAO.save(reserva, conn);

                // Actualizar estado habitación a OCUPADA
                String sqlHab = "UPDATE habitaciones SET estado='OCUPADA' WHERE id=?";
                try (var ps = conn.prepareStatement(sqlHab)) {
                    ps.setLong(1, habitacionId);
                    ps.executeUpdate();
                }

                conn.commit();
                logger.info("ReservaService.checkin",
                            "Reserva " + reserva.getId() + " creada exitosamente.");
            } catch (Exception ex) {
                conn.rollback();
                logger.error("ReservaService.checkin",
                             "Rollback ejecutado: " + ex.getMessage());
                throw new HotelNovaException("RES-004",
                        "Error al procesar check-in: " + ex.getMessage(), ex);
            }
        } catch (java.sql.SQLException e) {
            throw new HotelNovaException("DB-001",
                    "Error de conexión: " + e.getMessage(), e);
        }

        return reserva;
    }

    public BigDecimal realizarCheckout(Long reservaId) {

        Reserva reserva = reservaDAO.findById(reservaId)
                .orElseThrow(() -> new HotelNovaException("RES-005",
                        "Reserva no encontrada con ID: " + reservaId));

        if (reserva.getEstado() != EstadoReserva.ACTIVA) {
            throw new CheckoutSinCheckinException(reservaId);
        }

        Habitacion habitacion = habitacionDAO.findById(reserva.getHabitacionId())
                .orElseThrow(() -> new HotelNovaException("HAB-003",
                        "Habitación no encontrada."));

        // Calcular costo
        long noches = reserva.calcularNoches();
        BigDecimal subtotal = habitacion.getPrecioPorNoche()
                .multiply(BigDecimal.valueOf(noches));
        BigDecimal iva = BigDecimal.valueOf(config.getIva());
        BigDecimal costoTotal = subtotal.multiply(BigDecimal.ONE.add(iva))
                .setScale(2, RoundingMode.HALF_UP);

        // Transacción: actualizar reserva + liberar habitación
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try {
                reservaDAO.updateEstado(reservaId, EstadoReserva.FINALIZADA, costoTotal, conn);

                String sqlHab = "UPDATE habitaciones SET estado='DISPONIBLE' WHERE id=?";
                try (var ps = conn.prepareStatement(sqlHab)) {
                    ps.setLong(1, reserva.getHabitacionId());
                    ps.executeUpdate();
                }

                conn.commit();
                logger.info("ReservaService.checkout",
                            String.format("Reserva %d finalizada. Costo total: %s",
                                          reservaId, costoTotal.toPlainString()));
            } catch (Exception ex) {
                conn.rollback();
                logger.error("ReservaService.checkout",
                             "Rollback ejecutado: " + ex.getMessage());
                throw new HotelNovaException("RES-006",
                        "Error al procesar check-out: " + ex.getMessage(), ex);
            }
        } catch (java.sql.SQLException e) {
            throw new HotelNovaException("DB-001",
                    "Error de conexión: " + e.getMessage(), e);
        }

        return costoTotal;
    }

    public List<Reserva> listarTodas() {
        return reservaDAO.findAll();
    }

    public List<Reserva> listarActivas() {
        return reservaDAO.findActivas();
    }

    public List<Reserva> listarPorHuesped(Long huespedId) {
        return reservaDAO.findByHuesped(huespedId);
    }

    public Optional<Reserva> buscarPorId(Long id) {
        return reservaDAO.findById(id);
    }

    // Método de validación de fechas para uso en tests
    public void validarFechas(LocalDate checkin, LocalDate checkout) {
        if (checkin == null || checkout == null) {
            throw new FechaReservaInvalidaException("Las fechas no pueden ser nulas.");
        }
        if (!checkin.isBefore(checkout)) {
            throw new FechaReservaInvalidaException(
                    "Check-in debe ser anterior al check-out.");
        }
    }

    public BigDecimal calcularCosto(BigDecimal precioPorNoche,
                                    LocalDate checkin, LocalDate checkout) {
        long noches = java.time.temporal.ChronoUnit.DAYS.between(checkin, checkout);
        BigDecimal subtotal = precioPorNoche.multiply(BigDecimal.valueOf(noches));
        BigDecimal iva = BigDecimal.valueOf(config.getIva());
        return subtotal.multiply(BigDecimal.ONE.add(iva))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
