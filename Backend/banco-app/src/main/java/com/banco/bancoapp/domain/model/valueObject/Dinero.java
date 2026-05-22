package com.banco.bancoapp.domain.model.valueObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Dinero(BigDecimal valor) {

    public static final Dinero CERO = new Dinero(BigDecimal.ZERO);
    public static final Dinero LIMITE_DIARIO = new Dinero(new BigDecimal("1000.00"));

    public Dinero {
        Objects.requireNonNull(valor, "El valor del dinero no puede ser nulo");
        if (valor.scale() > 10) {
            throw new IllegalArgumentException("Precisión decimal excesiva");
        }
        valor = valor.setScale(2, RoundingMode.HALF_EVEN);
    }

    public static Dinero de(BigDecimal valor) {
        return new Dinero(valor);
    }

    public static Dinero de(String valor) {
        return new Dinero(new BigDecimal(valor));
    }

    public Dinero sumar(Dinero otro) {
        return new Dinero(this.valor.add(otro.valor));
    }

    public Dinero restar(Dinero otro) {
        return new Dinero(this.valor.subtract(otro.valor));
    }

    public boolean esNegativo() {
        return valor.compareTo(BigDecimal.ZERO) < 0;
    }

    public boolean esCero() {
        return valor.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean esMayorQue(Dinero otro) {
        return this.valor.compareTo(otro.valor) > 0;
    }

    public boolean esMenorQue(Dinero otro) {
        return this.valor.compareTo(otro.valor) < 0;
    }

    public boolean esMayorOIgualQue(Dinero otro) {
        return this.valor.compareTo(otro.valor) >= 0;
    }

    @Override
    public String toString() {
        return "$" + valor.toPlainString();
    }
}