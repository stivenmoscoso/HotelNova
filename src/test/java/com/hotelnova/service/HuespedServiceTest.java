package com.hotelnova.service;

import com.hotelnova.dao.HuespedDAO;
import com.hotelnova.exception.HotelNovaException;
import com.hotelnova.model.Huesped;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests de HuespedService")
class HuespedServiceTest {

    @Mock
    private HuespedDAO huespedDAO;

    private HuespedService service;

    @BeforeEach
    void setUp() {
        service = new HuespedService(huespedDAO);
    }

    @Test
    @DisplayName("Registrar huésped con documento único - Debe guardarse correctamente")
    void testRegistrarHuesped_DocumentoUnico_Exitoso() {
        Huesped huesped = new Huesped("Ana", "García", "ana@test.com",
                                       "3009876543", "98765432");
        when(huespedDAO.findByDocumento("98765432")).thenReturn(Optional.empty());
        when(huespedDAO.save(huesped)).thenAnswer(inv -> {
            Huesped h = inv.getArgument(0);
            h.setId(1L);
            return h;
        });

        Huesped resultado = service.registrarHuesped(huesped);

        assertNotNull(resultado.getId());
        assertEquals("Ana", resultado.getNombre());
        verify(huespedDAO).save(huesped);
    }

    @Test
    @DisplayName("Registrar huésped con documento duplicado - Debe lanzar excepción")
    void testRegistrarHuesped_DocumentoDuplicado_LanzaExcepcion() {
        Huesped huesped = new Huesped("Carlos", "López", "carlos@test.com",
                                       "3001111111", "11111111");
        Huesped existente = new Huesped("Pedro", "Ramírez", "pedro@test.com",
                                         "3002222222", "11111111");
        existente.setId(5L);

        when(huespedDAO.findByDocumento("11111111")).thenReturn(Optional.of(existente));

        assertThrows(HotelNovaException.class, () ->
                service.registrarHuesped(huesped));
        verify(huespedDAO, never()).save(any());
    }

    @Test
    @DisplayName("Listar huéspedes activos - Debe retornar solo activos")
    void testListarActivos_RetornaSoloActivos() {
        Huesped activo = new Huesped("María", "Torres", "maria@test.com",
                                      "3003333333", "33333333");
        activo.setActivo(true);

        when(huespedDAO.findActivos()).thenReturn(List.of(activo));

        List<Huesped> resultado = service.listarActivos();

        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).isActivo());
    }

    @Test
    @DisplayName("Toggle activo - Debe cambiar estado del huésped")
    void testToggleActivo_CambiaEstado() {
        when(huespedDAO.toggleActivo(1L, false)).thenReturn(true);

        boolean resultado = service.toggleActivo(1L, false);

        assertTrue(resultado);
        verify(huespedDAO).toggleActivo(1L, false);
    }

    @Test
    @DisplayName("Buscar por ID existente - Debe retornar el huésped")
    void testBuscarPorId_Existente_RetornaHuesped() {
        Huesped h = new Huesped("Luis", "Martínez", "luis@test.com",
                                 "3004444444", "44444444");
        h.setId(2L);
        when(huespedDAO.findById(2L)).thenReturn(Optional.of(h));

        Optional<Huesped> resultado = service.buscarPorId(2L);

        assertTrue(resultado.isPresent());
        assertEquals("Luis", resultado.get().getNombre());
    }

    @Test
    @DisplayName("Buscar por ID no existente - Debe retornar Optional vacío")
    void testBuscarPorId_NoExistente_RetornaVacio() {
        when(huespedDAO.findById(999L)).thenReturn(Optional.empty());

        Optional<Huesped> resultado = service.buscarPorId(999L);

        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("Actualizar huésped - Debe retornar true en éxito")
    void testActualizarHuesped_Exitoso() {
        Huesped huesped = new Huesped("Roberto", "Silva", "rob@test.com",
                                       "3005555555", "55555555");
        huesped.setId(3L);
        when(huespedDAO.update(huesped)).thenReturn(true);

        boolean resultado = service.actualizarHuesped(huesped);

        assertTrue(resultado);
    }
}