package com.banco.bancoapp.application.service;

import com.banco.bancoapp.domain.exception.CupoDiarioExcedidoException;
import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import com.banco.bancoapp.domain.exception.SaldoInsuficienteException;
import com.banco.bancoapp.domain.model.Cuenta;
import com.banco.bancoapp.domain.model.Movimiento;
import com.banco.bancoapp.domain.model.enums.TipoMovimiento;
import com.banco.bancoapp.domain.model.valueObject.Dinero;
import com.banco.bancoapp.domain.port.in.MovimientoUseCase;
import com.banco.bancoapp.domain.port.out.CuentaRepositoryPort;
import com.banco.bancoapp.domain.port.out.MovimientoRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovimientoService implements MovimientoUseCase {

    private final MovimientoRepositoryPort movimientoRepositoryPort;
    private final CuentaRepositoryPort cuentaRepositoryPort;

    @Override
    @Transactional
    public Movimiento registrarMovimiento(String numeroCuenta, Movimiento movimiento) {
        Cuenta cuenta = cuentaRepositoryPort.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta", "numeroCuenta", numeroCuenta));

        Dinero valorMovimiento = movimiento.getValor();

        if (movimiento.getTipoMovimiento() == TipoMovimiento.DEBITO) {
            validarSaldoDisponible(cuenta, valorMovimiento);
            validarCupoDiario(numeroCuenta, valorMovimiento);
            Dinero nuevoSaldo = cuenta.getSaldoDisponible().restar(valorMovimiento);
            cuenta.setSaldoDisponible(nuevoSaldo);
            movimiento.setValor(new Dinero(valorMovimiento.valor().negate()));
            movimiento.setSaldo(nuevoSaldo);
        } else {
            Dinero nuevoSaldo = cuenta.getSaldoDisponible().sumar(valorMovimiento);
            cuenta.setSaldoDisponible(nuevoSaldo);
            movimiento.setSaldo(nuevoSaldo);
        }

        movimiento.setCuentaId(cuenta.getId());
        movimiento.setNumeroCuenta(numeroCuenta);
        movimiento.setFecha(LocalDateTime.now());

        cuentaRepositoryPort.save(cuenta);
        return movimientoRepositoryPort.save(movimiento);
    }

    private void validarSaldoDisponible(Cuenta cuenta, Dinero valor) {
        if (cuenta.getSaldoDisponible().esCero() ||
                cuenta.getSaldoDisponible().esMenorQue(valor)) {
            throw new SaldoInsuficienteException();
        }
    }

    private void validarCupoDiario(String numeroCuenta, Dinero valor) {
        LocalDateTime inicioDia = LocalDate.now().atStartOfDay();
        Dinero totalDebitoHoy = movimientoRepositoryPort.sumDebitosDiarios(numeroCuenta, inicioDia);
        Dinero totalConNuevo = totalDebitoHoy.sumar(valor);

        if (totalConNuevo.esMayorQue(Dinero.LIMITE_DIARIO)) {
            throw new CupoDiarioExcedidoException();
        }
    }

    @Override
    public Movimiento obtenerMovimientoPorId(Long id) {
        return movimientoRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento", "id", id));
    }

    @Override
    public List<Movimiento> obtenerTodosLosMovimientos() {
        return movimientoRepositoryPort.findAll();
    }

    @Override
    @Transactional
    public Movimiento actualizarMovimiento(Long id, Movimiento movimiento) {
        Movimiento existente = obtenerMovimientoPorId(id);
        movimiento.setId(existente.getId());
        return movimientoRepositoryPort.save(movimiento);
    }

    @Override
    @Transactional
    public void eliminarMovimiento(Long id) {
        movimientoRepositoryPort.deleteById(id);
    }
}