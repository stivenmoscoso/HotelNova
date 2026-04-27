package com.hotelnova.service;

import com.hotelnova.config.AppConfig;
import com.hotelnova.dao.HabitacionDAO;
import com.hotelnova.dao.HuespedDAO;
import com.hotelnova.dao.ReservaDAO;
import com.hotelnova.exception.*;
import com.hotelnova.model.Habitacion;
import com.hotelnova.model.Huesped;
import com.hotelnova.model.Reserva;
import com.hotelnova.model.enums.EstadoHabitacion;
import com.hotelnova.model.enums.EstadoReserva;
import com.hotelnova.model.enums.TipoHabitacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests de ReservaService")
class ReservaServiceTest {

    @Mock
    private ReservaDAO reservaDAO;

    @Mock
    private HabitacionDAO habitacionDAO;

    @Mock
    private HuespedDAO huespedDAO;

    @Mock
    private AppConfig config;

    private ReservaService service;

    private Habitacion habitacionDisponible;
    private Huesped huespedActivo;

    @BeforeEach
    void setUp() {
        service = new ReservaService(reservaDAO, habitacionDAO, huespedDAO, config);

        habitacionDisponible = new Habitacion("101", TipoHabitacion.DOBLE, 2,
                                               new BigDecimal("200000"));
        habitacionDisponible.setId(1L);
        habitacionDisponible.setEstado(EstadoHabitacion.DISPONIBLE);
        habitacionDisponible.setActiva(true);

        huespedActivo = new Huesped("Juan", "Pérez", "juan@test.com",
                                     "3001234567", "12345678");
        huespedActivo.setId(1L);
        huespedActivo.setActivo(true);

        lenient().when(config.getIva()).thenReturn(0.19);
    }

    // ─── Validación de fechas ──────────────────────────────────────────────────

    @Test
    @DisplayName("Validar fechas - Check-in igual a check-out debe lanzar excepción")
    void testValidarFechas_CheckinIgualCheckout_LanzaExcepcion() {
        LocalDate fecha = LocalDate.of(2025, 8, 1);
        assertThrows(FechaReservaInvalidaException.class, () ->
                service.validarFechas(fecha, fecha));
    }

    @Test
    @DisplayName("Validar fechas - Check-in posterior al check-out debe lanzar excepción")
    void testValidarFechas_CheckinPosteriorCheckout_LanzaExcepcion() {
        LocalDate checkin = LocalDate.of(2025, 8, 10);
        LocalDate checkout = LocalDate.of(2025, 8, 5);
        assertThrows(FechaReservaInvalidaException.class, () ->
                service.validarFechas(checkin, checkout));
    }

    @Test
    @DisplayName("Validar fechas - Fechas válidas no deben lanzar excepción")
    void testValidarFechas_FechasValidas_NoLanzaExcepcion() {
        LocalDate checkin = LocalDate.of(2025, 8, 1);
        LocalDate checkout = LocalDate.of(2025, 8, 5);
        assertDoesNotThrow(() -> service.validarFechas(checkin, checkout));
    }

    @Test
    @DisplayName("Validar fechas - Fechas nulas deben lanzar excepción")
    void testValidarFechas_FechasNulas_LanzaExcepcion() {
        assertThrows(FechaReservaInvalidaException.class, () ->
                service.validarFechas(null, null));
    }

    // ─── Habitación no disponible ──────────────────────────────────────────────

    @Test
    @DisplayName("Check-in con habitación ocupada - Debe lanzar excepción")
    void testCheckin_HabitacionOcupada_LanzaExcepcion() {
        habitacionDisponible.setEstado(EstadoHabitacion.OCUPADA);
        when(habitacionDAO.findById(1L)).thenReturn(Optional.of(habitacionDisponible));

        LocalDate checkin = LocalDate.now().plusDays(1);
        LocalDate checkout = LocalDate.now().plusDays(5);

        assertThrows(HabitacionNoDisponibleException.class, () ->
                service.realizarCheckin(1L, 1L, checkin, checkout));
    }

    // ─── Huésped inactivo ─────────────────────────────────────────────────────

    @Test
    @DisplayName("Check-in con huésped inactivo - Debe lanzar excepción")
    void testCheckin_HuespedInactivo_LanzaExcepcion() {
        huespedActivo.setActivo(false);
        when(habitacionDAO.findById(1L)).thenReturn(Optional.of(habitacionDisponible));
        when(huespedDAO.findById(1L)).thenReturn(Optional.of(huespedActivo));

        LocalDate checkin = LocalDate.now().plusDays(1);
        LocalDate checkout = LocalDate.now().plusDays(5);

        assertThrows(HuespedInactivoException.class, () ->
                service.realizarCheckin(1L, 1L, checkin, checkout));
    }

    // ─── Solapamiento de reservas ──────────────────────────────────────────────

    @Test
    @DisplayName("Check-in con reserva solapada - Debe lanzar excepción")
    void testCheckin_ReservaSolapada_LanzaExcepcion() {
        when(habitacionDAO.findById(1L)).thenReturn(Optional.of(habitacionDisponible));
        when(huespedDAO.findById(1L)).thenReturn(Optional.of(huespedActivo));

        LocalDate checkin = LocalDate.now().plusDays(1);
        LocalDate checkout = LocalDate.now().plusDays(5);

        when(reservaDAO.existeSolapamiento(1L, checkin, checkout, null)).thenReturn(true);

        assertThrows(ReservaSolapadaException.class, () ->
                service.realizarCheckin(1L, 1L, checkin, checkout));
    }

    // ─── Check-out sin check-in ───────────────────────────────────────────────

    @Test
    @DisplayName("Check-out con reserva ya finalizada - Debe lanzar excepción")
    void testCheckout_ReservaNoActiva_LanzaExcepcion() {
        Reserva reservaFinalizada = new Reserva(1L, 1L,
                LocalDate.now().minusDays(5), LocalDate.now().minusDays(1));
        reservaFinalizada.setId(10L);
        reservaFinalizada.setEstado(EstadoReserva.FINALIZADA);

        when(reservaDAO.findById(10L)).thenReturn(Optional.of(reservaFinalizada));

        assertThrows(CheckoutSinCheckinException.class, () ->
                service.realizarCheckout(10L));
    }

    @Test
    @DisplayName("Check-out con reserva inexistente - Debe lanzar HotelNovaException")
    void testCheckout_ReservaNoExistente_LanzaExcepcion() {
        when(reservaDAO.findById(999L)).thenReturn(Optional.empty());

        assertThrows(HotelNovaException.class, () ->
                service.realizarCheckout(999L));
    }

    // ─── Cálculo de costo ─────────────────────────────────────────────────────

    @Test
    @DisplayName("Calcular costo estadía - 4 noches a $200.000 con IVA 19%")
    void testCalcularCosto_4Noches_ConIva() {
        BigDecimal precioPorNoche = new BigDecimal("200000");
        LocalDate checkin = LocalDate.of(2025, 8, 1);
        LocalDate checkout = LocalDate.of(2025, 8, 5); // 4 noches

        BigDecimal resultado = service.calcularCosto(precioPorNoche, checkin, checkout);

        // 200000 * 4 = 800000 + 19% = 952000
        assertEquals(new BigDecimal("952000.00"), resultado);
    }

    @Test
    @DisplayName("Calcular costo estadía - 1 noche a $150.000 con IVA 19%")
    void testCalcularCosto_1Noche_ConIva() {
        BigDecimal precioPorNoche = new BigDecimal("150000");
        LocalDate checkin = LocalDate.of(2025, 8, 1);
        LocalDate checkout = LocalDate.of(2025, 8, 2); // 1 noche

        BigDecimal resultado = service.calcularCosto(precioPorNoche, checkin, checkout);

        // 150000 * 1 = 150000 + 19% = 178500
        assertEquals(new BigDecimal("178500.00"), resultado);
    }

    @Test
    @DisplayName("Calcular costo - Precio cero debe ser costo cero")
    void testCalcularCosto_PrecioCero_RetornaCero() {
        BigDecimal precioCero = BigDecimal.ZERO;
        LocalDate checkin = LocalDate.of(2025, 8, 1);
        LocalDate checkout = LocalDate.of(2025, 8, 3);

        BigDecimal resultado = service.calcularCosto(precioCero, checkin, checkout);

        assertEquals(new BigDecimal("0.00"), resultado);
    }
}
