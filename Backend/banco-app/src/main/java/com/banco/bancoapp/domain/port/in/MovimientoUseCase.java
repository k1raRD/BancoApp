package com.banco.bancoapp.domain.port.in;

import com.banco.bancoapp.domain.model.Movimiento;

import java.util.List;

public interface MovimientoUseCase {
    Movimiento registrarMovimiento(String numeroCuenta, Movimiento movimiento);
    Movimiento obtenerMovimientoPorId(Long id);
    List<Movimiento> obtenerTodosLosMovimientos();
    Movimiento actualizarMovimiento(Long id, Movimiento movimiento);
    void eliminarMovimiento(Long id);
}
