package com.hotelnova.dao;

import com.hotelnova.model.Habitacion;
import com.hotelnova.model.enums.EstadoHabitacion;
import com.hotelnova.model.enums.TipoHabitacion;
import java.util.List;
import java.util.Optional;

public interface HabitacionDAO {
    Habitacion save(Habitacion habitacion);
    Optional<Habitacion> findById(Long id);
    Optional<Habitacion> findByNumero(String numero);
    List<Habitacion> findAll();
    List<Habitacion> findByTipo(TipoHabitacion tipo);
    List<Habitacion> findByEstado(EstadoHabitacion estado);
    boolean update(Habitacion habitacion);
    boolean updateEstado(Long id, EstadoHabitacion estado);
    boolean toggleActiva(Long id, boolean activa);
    boolean existsByNumero(String numero);
}