package com.hotelnova.exception;

public class HabitacionDuplicadaException extends HotelNovaException {
    public HabitacionDuplicadaException(String numero) {
        super("HAB-001",
              "Ya existe una habitación con el número: " + numero);
    }
}