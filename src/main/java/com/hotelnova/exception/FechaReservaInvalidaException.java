package com.hotelnova.exception;

public class FechaReservaInvalidaException extends HotelNovaException {
    public FechaReservaInvalidaException(String detalle) {
        super("RES-001", "Fecha de reserva inválida: " + detalle);
    }
}