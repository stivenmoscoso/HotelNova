package com.hotelnova.model;

import com.hotelnova.model.enums.EstadoHabitacion;
import com.hotelnova.model.enums.TipoHabitacion;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Habitacion {
    private Long id;
    private String numero;
    private TipoHabitacion tipo;
    private int capacidad;
    private BigDecimal precioPorNoche;
    private EstadoHabitacion estado;
    private boolean isActiva;
    private LocalDateTime createdAt;

    public Habitacion() {}

    public Habitacion(String numero, TipoHabitacion tipo, int capacidad,
                      BigDecimal precioPorNoche) {
        this.numero = numero;
        this.tipo = tipo;
        this.capacidad = capacidad;
        this.precioPorNoche = precioPorNoche;
        this.estado = EstadoHabitacion.DISPONIBLE;
        this.isActiva = true;
        this.createdAt = LocalDateTime.now();
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public TipoHabitacion getTipo() { return tipo; }
    public void setTipo(TipoHabitacion tipo) { this.tipo = tipo; }

    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }

    public BigDecimal getPrecioPorNoche() { return precioPorNoche; }
    public void setPrecioPorNoche(BigDecimal precioPorNoche) {
        this.precioPorNoche = precioPorNoche;
    }

    public EstadoHabitacion getEstado() { return estado; }
    public void setEstado(EstadoHabitacion estado) { this.estado = estado; }

    public boolean isActiva() { return isActiva; }
    public void setActiva(boolean activa) { isActiva = activa; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return String.format("Habitacion{id=%d, numero='%s', tipo=%s, precio=%s, estado=%s}",
                id, numero, tipo,
                precioPorNoche != null ? precioPorNoche.toPlainString() : "N/A",
                estado);
    }
}
