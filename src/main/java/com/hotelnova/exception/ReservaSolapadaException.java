package com.hotelnova.exception;

public class ReservaSolapadaException extends HotelNovaException {
    public ReservaSolapadaException(String numero) {
        super("RES-002",
              "La habitación " + numero + " ya tiene una reserva en ese rango de fechas.");
    }
}