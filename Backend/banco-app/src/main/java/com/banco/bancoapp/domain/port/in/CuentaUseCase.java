package com.banco.bancoapp.domain.port.in;

import com.banco.bancoapp.domain.model.Cuenta;

import java.util.List;

public interface CuentaUseCase {
    Cuenta crearCuenta(Cuenta cuenta);
    Cuenta obtenerCuentaPorNumero(String numeroCuenta);
    List<Cuenta> obtenerTodasLasCuentas();
    Cuenta actualizarCuenta(String numeroCuenta, Cuenta cuenta);
    Cuenta actualizarCuentaParcial(String numeroCuenta, Cuenta cuenta);
    void eliminarCuenta(String numeroCuenta);
}
