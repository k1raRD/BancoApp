package com.banco.bancoapp.domain.exception;

public class CupoDiarioExcedidoException extends RuntimeException {
    public CupoDiarioExcedidoException() {
        super("Cupo diario Excedido");
    }
}
