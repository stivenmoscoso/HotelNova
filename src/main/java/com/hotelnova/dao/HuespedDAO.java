package com.hotelnova.dao;

import com.hotelnova.model.Huesped;
import java.util.List;
import java.util.Optional;

public interface HuespedDAO {
    Huesped save(Huesped huesped);
    Optional<Huesped> findById(Long id);
    Optional<Huesped> findByDocumento(String documento);
    List<Huesped> findAll();
    List<Huesped> findActivos();
    boolean update(Huesped huesped);
    boolean toggleActivo(Long id, boolean activo);
}