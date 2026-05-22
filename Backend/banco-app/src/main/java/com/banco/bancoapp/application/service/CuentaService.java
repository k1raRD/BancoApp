package com.banco.bancoapp.application.service;

import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import com.banco.bancoapp.domain.model.Cuenta;
import com.banco.bancoapp.domain.port.in.CuentaUseCase;
import com.banco.bancoapp.domain.port.out.ClienteRepositoryPort;
import com.banco.bancoapp.domain.port.out.CuentaRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CuentaService implements CuentaUseCase {

    private final CuentaRepositoryPort cuentaRepositoryPort;
    private final ClienteRepositoryPort clienteRepositoryPort;

    @Override
    @Transactional
    public Cuenta crearCuenta(Cuenta cuenta) {
        if (!clienteRepositoryPort.existsByClienteId(cuenta.getClienteId())) {
            throw new ResourceNotFoundException("Cliente", "clienteId", cuenta.getClienteId());
        }
        if (cuentaRepositoryPort.existsByNumeroCuenta(cuenta.getNumeroCuenta())) {
            throw new IllegalArgumentException("Ya existe una cuenta con número: " + cuenta.getNumeroCuenta());
        }
        cuenta.setSaldoDisponible(cuenta.getSaldoInicial());
        return cuentaRepositoryPort.save(cuenta);
    }

    @Override
    public Cuenta obtenerCuentaPorNumero(String numeroCuenta) {
        return cuentaRepositoryPort.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta", "numeroCuenta", numeroCuenta));
    }

    @Override
    public List<Cuenta> obtenerTodasLasCuentas() {
        return cuentaRepositoryPort.findAll();
    }

    @Override
    @Transactional
    public Cuenta actualizarCuenta(String numeroCuenta, Cuenta cuentaActualizada) {
        Cuenta existente = obtenerCuentaPorNumero(numeroCuenta);
        cuentaActualizada.setId(existente.getId());
        cuentaActualizada.setNumeroCuenta(numeroCuenta);
        return cuentaRepositoryPort.save(cuentaActualizada);
    }

    @Override
    @Transactional
    public Cuenta actualizarCuentaParcial(String numeroCuenta, Cuenta cuentaParcial) {
        Cuenta existente = obtenerCuentaPorNumero(numeroCuenta);

        if (cuentaParcial.getTipoCuenta() != null) existente.setTipoCuenta(cuentaParcial.getTipoCuenta());
        if (cuentaParcial.getSaldoInicial() != null) existente.setSaldoInicial(cuentaParcial.getSaldoInicial());
        if (cuentaParcial.getEstado() != null) existente.setEstado(cuentaParcial.getEstado());
        if (cuentaParcial.getClienteId() != null) existente.setClienteId(cuentaParcial.getClienteId());

        return cuentaRepositoryPort.save(existente);
    }

    @Override
    @Transactional
    public void eliminarCuenta(String numeroCuenta) {
        cuentaRepositoryPort.deleteByNumeroCuenta(numeroCuenta);
    }
}