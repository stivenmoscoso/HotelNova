package com.hotelnova.exception;

public class CheckoutSinCheckinException extends HotelNovaException {
    public CheckoutSinCheckinException(Long reservaId) {
        super("RES-003",
              "No se puede hacer check-out. La reserva " + reservaId + " no está activa.");
    }
}