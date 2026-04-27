package com.hotelnova.exception;

public class HotelNovaException extends RuntimeException {
    private final String codigo;

    public HotelNovaException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public HotelNovaException(String codigo, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigo = codigo;
    }

    public String getCodigo() { return codigo; }
}