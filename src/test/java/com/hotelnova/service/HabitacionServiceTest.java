package com.hotelnova.service;

import com.hotelnova.dao.HabitacionDAO;
import com.hotelnova.exception.HabitacionDuplicadaException;
import com.hotelnova.model.Habitacion;
import com.hotelnova.model.enums.EstadoHabitacion;
import com.hotelnova.model.enums.TipoHabitacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests de HabitacionService")
class HabitacionServiceTest {

    @Mock
    private HabitacionDAO habitacionDAO;

    private HabitacionService service;

    @BeforeEach
    void setUp() {
        service = new HabitacionService(habitacionDAO);
    }

    @Test
    @DisplayName("Registrar habitación con número único - Debe guardarse correctamente")
    void testRegistrarHabitacion_NumeroUnico_Exitoso() {
        // Arrange
        Habitacion habitacion = new Habitacion("101", TipoHabitacion.SIMPLE, 2,
                                               new BigDecimal("150000"));
        when(habitacionDAO.existsByNumero("101")).thenReturn(false);
        when(habitacionDAO.save(habitacion)).thenAnswer(inv -> {
            Habitacion h = inv.getArgument(0);
            h.setId(1L);
            return h;
        });

        // Act
        Habitacion resultado = service.registrarHabitacion(habitacion);

        // Assert
        assertNotNull(resultado.getId());
        assertEquals("101", resultado.getNumero());
        verify(habitacionDAO).save(habitacion);
    }

    @Test
    @DisplayName("Registrar habitación con número duplicado - Debe lanzar excepción")
    void testRegistrarHabitacion_NumeroDuplicado_LanzaExcepcion() {
        // Arrange
        Habitacion habitacion = new Habitacion("101", TipoHabitacion.SIMPLE, 2,
                                               new BigDecimal("150000"));
        when(habitacionDAO.existsByNumero("101")).thenReturn(true);

        // Act & Assert
        assertThrows(HabitacionDuplicadaException.class, () ->
                service.registrarHabitacion(habitacion));

        verify(habitacionDAO, never()).save(any());
    }

    @Test
    @DisplayName("Verificar existencia de número - Debe retornar true si existe")
    void testExisteNumero_CuandoExiste_RetornaTrue() {
        when(habitacionDAO.existsByNumero("202")).thenReturn(true);
        assertTrue(service.existeNumero("202"));
    }

    @Test
    @DisplayName("Listar habitaciones - Debe retornar la lista completa")
    void testListarTodas_RetornaLista() {
        List<Habitacion> habitaciones = Arrays.asList(
                new Habitacion("101", TipoHabitacion.SIMPLE, 2, new BigDecimal("100000")),
                new Habitacion("201", TipoHabitacion.SUITE, 4, new BigDecimal("300000"))
        );
        when(habitacionDAO.findAll()).thenReturn(habitaciones);

        List<Habitacion> resultado = service.listarTodas();

        assertEquals(2, resultado.size());
        verify(habitacionDAO).findAll();
    }

    @Test
    @DisplayName("Filtrar por tipo - Debe retornar solo habitaciones de ese tipo")
    void testFiltrarPorTipo_RetornaFiltrado() {
        Habitacion suite = new Habitacion("401", TipoHabitacion.SUITE, 4,
                                          new BigDecimal("400000"));
        when(habitacionDAO.findByTipo(TipoHabitacion.SUITE))
                .thenReturn(List.of(suite));

        List<Habitacion> resultado = service.filtrarPorTipo(TipoHabitacion.SUITE);

        assertEquals(1, resultado.size());
        assertEquals(TipoHabitacion.SUITE, resultado.get(0).getTipo());
    }

    @Test
    @DisplayName("Toggle activa - Debe cambiar el estado de la habitación")
    void testToggleActiva_CambiaEstado() {
        when(habitacionDAO.toggleActiva(1L, false)).thenReturn(true);

        boolean resultado = service.toggleActiva(1L, false);

        assertTrue(resultado);
        verify(habitacionDAO).toggleActiva(1L, false);
    }
}