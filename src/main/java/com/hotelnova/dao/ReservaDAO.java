package com.hotelnova.dao;

import com.hotelnova.model.Reserva;
import com.hotelnova.model.enums.EstadoReserva;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservaDAO {
    Reserva save(Reserva reserva, java.sql.Connection conn) throws java.sql.SQLException;
    Optional<Reserva> findById(Long id);
    List<Reserva> findAll();
    List<Reserva> findActivas();
    List<Reserva> findByHuesped(Long huespedId);
    boolean existeSolapamiento(Long habitacionId, LocalDate checkin,
                                LocalDate checkout, Long excludeId);
    boolean updateEstado(Long id, EstadoReserva estado,
                         BigDecimal costoTotal, java.sql.Connection conn)
            throws java.sql.SQLException;
}