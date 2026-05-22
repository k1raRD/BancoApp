package com.banco.bancoapp.domain.port.out;

import com.banco.bancoapp.domain.model.Movimiento;
import com.banco.bancoapp.domain.model.valueObject.Dinero;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MovimientoRepositoryPort {
    Movimiento save(Movimiento movimiento);
    Optional<Movimiento> findById(Long id);
    List<Movimiento> findAll();
    void deleteById(Long id);
    List<Movimiento> findByCuentaAndFechaRange(String numeroCuenta, LocalDateTime inicio, LocalDateTime fin);
    List<Movimiento> findByClienteAndFechaRange(String clienteId, LocalDateTime inicio, LocalDateTime fin);

    Dinero sumDebitosDiarios(String numeroCuenta, LocalDateTime inicioDia);
}
