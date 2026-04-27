package com.hotelnova.service;

import com.hotelnova.dao.HabitacionDAO;
import com.hotelnova.dao.impl.HabitacionDAOImpl;
import com.hotelnova.exception.HabitacionDuplicadaException;
import com.hotelnova.model.Habitacion;
import com.hotelnova.model.enums.EstadoHabitacion;
import com.hotelnova.model.enums.TipoHabitacion;
import com.hotelnova.util.AppLogger;

import java.util.List;
import java.util.Optional;

public class HabitacionService {

    private final HabitacionDAO habitacionDAO;
    private final AppLogger logger = AppLogger.getInstance();

    // Constructor para producción
    public HabitacionService() {
        this.habitacionDAO = new HabitacionDAOImpl();
    }

    // Constructor para testing (inyección de dependencias)
    public HabitacionService(HabitacionDAO habitacionDAO) {
        this.habitacionDAO = habitacionDAO;
    }

    public Habitacion registrarHabitacion(Habitacion habitacion) {
        logger.info("HabitacionService.registrar", "Número: " + habitacion.getNumero());

        if (habitacionDAO.existsByNumero(habitacion.getNumero())) {
            throw new HabitacionDuplicadaException(habitacion.getNumero());
        }

        return habitacionDAO.save(habitacion);
    }

    public boolean actualizarHabitacion(Habitacion habitacion) {
        Optional<Habitacion> existente = habitacionDAO.findByNumero(habitacion.getNumero());
        if (existente.isPresent() && !existente.get().getId().equals(habitacion.getId())) {
            throw new HabitacionDuplicadaException(habitacion.getNumero());
        }
        return habitacionDAO.update(habitacion);
    }

    public List<Habitacion> listarTodas() {
        return habitacionDAO.findAll();
    }

    public List<Habitacion> filtrarPorTipo(TipoHabitacion tipo) {
        return habitacionDAO.findByTipo(tipo);
    }

    public List<Habitacion> filtrarPorEstado(EstadoHabitacion estado) {
        return habitacionDAO.findByEstado(estado);
    }

    public Optional<Habitacion> buscarPorId(Long id) {
        return habitacionDAO.findById(id);
    }

    public boolean toggleActiva(Long id, boolean activa) {
        return habitacionDAO.toggleActiva(id, activa);
    }

    public boolean existeNumero(String numero) {
        return habitacionDAO.existsByNumero(numero);
    }
}