package com.hotelnova.exception;

public class HabitacionNoDisponibleException extends HotelNovaException {
    public HabitacionNoDisponibleException(String numero) {
        super("HAB-002",
              "La habitación " + numero + " no está disponible para la reserva.");
    }
}