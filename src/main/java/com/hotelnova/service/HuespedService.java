package com.hotelnova.service;

import com.hotelnova.dao.HuespedDAO;
import com.hotelnova.dao.impl.HuespedDAOImpl;
import com.hotelnova.exception.HotelNovaException;
import com.hotelnova.model.Huesped;
import com.hotelnova.util.AppLogger;

import java.util.List;
import java.util.Optional;

public class HuespedService {

    private final HuespedDAO huespedDAO;
    private final AppLogger logger = AppLogger.getInstance();

    public HuespedService() {
        this.huespedDAO = new HuespedDAOImpl();
    }

    public HuespedService(HuespedDAO huespedDAO) {
        this.huespedDAO = huespedDAO;
    }

    public Huesped registrarHuesped(Huesped huesped) {
        logger.info("HuespedService.registrar", "Documento: " + huesped.getDocumento());

        if (huespedDAO.findByDocumento(huesped.getDocumento()).isPresent()) {
            throw new HotelNovaException("HUE-002",
                    "Ya existe un huésped con el documento: " + huesped.getDocumento());
        }
        return huespedDAO.save(huesped);
    }

    public boolean actualizarHuesped(Huesped huesped) {
        return huespedDAO.update(huesped);
    }

    public List<Huesped> listarTodos() {
        return huespedDAO.findAll();
    }

    public List<Huesped> listarActivos() {
        return huespedDAO.findActivos();
    }

    public Optional<Huesped> buscarPorId(Long id) {
        return huespedDAO.findById(id);
    }

    public boolean toggleActivo(Long id, boolean activo) {
        return huespedDAO.toggleActivo(id, activo);
    }
}