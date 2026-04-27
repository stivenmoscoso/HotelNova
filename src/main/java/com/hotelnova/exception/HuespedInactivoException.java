package com.hotelnova.exception;

public class HuespedInactivoException extends HotelNovaException {
    public HuespedInactivoException(Long huespedId) {
        super("HUE-001",
              "El huésped con ID " + huespedId + " se encuentra inactivo.");
    }
}