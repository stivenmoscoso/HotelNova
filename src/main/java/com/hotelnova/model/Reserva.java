package com.hotelnova.model;

import com.hotelnova.model.enums.EstadoReserva;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Reserva {
    private Long id;
    private Long habitacionId;
    private Long huespedId;
    private LocalDate fechaCheckin;
    private LocalDate fechaCheckout;
    private EstadoReserva estado;
    private BigDecimal costoTotal;
    private LocalDateTime createdAt;

    // Relaciones para display
    private Habitacion habitacion;
    private Huesped huesped;

    public Reserva() {}

    public Reserva(Long habitacionId, Long huespedId,
                   LocalDate fechaCheckin, LocalDate fechaCheckout) {
        this.habitacionId = habitacionId;
        this.huespedId = huespedId;
        this.fechaCheckin = fechaCheckin;
        this.fechaCheckout = fechaCheckout;
        this.estado = EstadoReserva.ACTIVA;
        this.createdAt = LocalDateTime.now();
    }

    public long calcularNoches() {
        return ChronoUnit.DAYS.between(fechaCheckin, fechaCheckout);
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getHabitacionId() { return habitacionId; }
    public void setHabitacionId(Long habitacionId) { this.habitacionId = habitacionId; }

    public Long getHuespedId() { return huespedId; }
    public void setHuespedId(Long huespedId) { this.huespedId = huespedId; }

    public LocalDate getFechaCheckin() { return fechaCheckin; }
    public void setFechaCheckin(LocalDate fechaCheckin) { this.fechaCheckin = fechaCheckin; }

    public LocalDate getFechaCheckout() { return fechaCheckout; }
    public void setFechaCheckout(LocalDate fechaCheckout) { this.fechaCheckout = fechaCheckout; }

    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }

    public BigDecimal getCostoTotal() { return costoTotal; }
    public void setCostoTotal(BigDecimal costoTotal) { this.costoTotal = costoTotal; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Habitacion getHabitacion() { return habitacion; }
    public void setHabitacion(Habitacion habitacion) { this.habitacion = habitacion; }

    public Huesped getHuesped() { return huesped; }
    public void setHuesped(Huesped huesped) { this.huesped = huesped; }
}