package com.banco.bancoapp.application.service;

import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import com.banco.bancoapp.domain.model.Cuenta;
import com.banco.bancoapp.domain.model.Movimiento;
import com.banco.bancoapp.domain.model.enums.TipoMovimiento;
import com.banco.bancoapp.domain.port.in.ReporteUseCase;
import com.banco.bancoapp.domain.port.out.ClienteRepositoryPort;
import com.banco.bancoapp.domain.port.out.CuentaRepositoryPort;
import com.banco.bancoapp.domain.port.out.MovimientoRepositoryPort;
import com.banco.bancoapp.infrastructure.dto.response.EstadoCuentaResponse;
import com.banco.bancoapp.infrastructure.dto.response.ReporteResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteService implements ReporteUseCase {
    private final MovimientoRepositoryPort movimientoRepositoryPort;
    private final ClienteRepositoryPort    clienteRepositoryPort;
    private final CuentaRepositoryPort     cuentaRepositoryPort;

    @Override
    public EstadoCuentaResponse generarReporte(String clienteId, LocalDate fechaInicio, LocalDate fechaFin) {

        var cliente = clienteRepositoryPort.findByClienteId(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente", "clienteId", clienteId));

        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin    = fechaFin.atTime(23, 59, 59);

        List<Movimiento> movimientos = movimientoRepositoryPort
                .findByClienteAndFechaRange(clienteId, inicio, fin);

        Map<String, Cuenta> cuentaMap = cuentaRepositoryPort
                .findByClienteId(clienteId)
                .stream()
                .collect(Collectors.toMap(Cuenta::getNumeroCuenta, c -> c));

        List<ReporteResponse> detalle = movimientos.stream()
                .map(m -> {
                    Cuenta cuenta = cuentaMap.get(m.getNumeroCuenta());
                    return ReporteResponse.builder()
                            .fecha(m.getFecha())
                            .cliente(cliente.getNombre())
                            .numeroCuenta(m.getNumeroCuenta())
                            .tipoCuenta(cuenta != null ? cuenta.getTipoCuenta().name() : "N/A")
                            .saldoInicial(cuenta != null ? cuenta.getSaldoInicial().valor() : BigDecimal.ZERO)
                            .estado(cuenta != null ? cuenta.getEstado() : false)
                            .movimiento(m.getValor().valor())
                            .saldoDisponible(m.getSaldo().valor())
                            .build();
                })
                .toList();

        List<EstadoCuentaResponse.ResumenCuenta> resumen = cuentaMap.values()
                .stream()
                .map(cuenta -> {
                    List<Movimiento> movsCuenta = movimientos.stream()
                            .filter(m -> m.getNumeroCuenta()
                                    .equals(cuenta.getNumeroCuenta()))
                            .toList();

                    BigDecimal totalCreditos = movsCuenta.stream()
                            .filter(m -> m.getTipoMovimiento() == TipoMovimiento.CREDITO)
                            .map(m -> m.getValor().valor())
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal totalDebitos = movsCuenta.stream()
                            .filter(m -> m.getTipoMovimiento() == TipoMovimiento.DEBITO)
                            .map(m -> m.getValor().valor().abs())
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return EstadoCuentaResponse.ResumenCuenta.builder()
                            .numeroCuenta(cuenta.getNumeroCuenta())
                            .tipoCuenta(cuenta.getTipoCuenta().name())
                            .saldoInicial(cuenta.getSaldoInicial().valor())
                            .saldoDisponible(cuenta.getSaldoDisponible().valor())
                            .totalCreditos(totalCreditos)
                            .totalDebitos(totalDebitos)
                            .estado(cuenta.getEstado())
                            .build();
                })
                .toList();

        BigDecimal totalCreditos = detalle.stream()
                .filter(r -> r.getMovimiento().compareTo(BigDecimal.ZERO) > 0)
                .map(ReporteResponse::getMovimiento)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDebitos = detalle.stream()
                .filter(r -> r.getMovimiento().compareTo(BigDecimal.ZERO) < 0)
                .map(r -> r.getMovimiento().abs())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return EstadoCuentaResponse.builder()
                .clienteId(clienteId)
                .clienteNombre(cliente.getNombre())
                .movimientos(detalle)
                .resumenCuentas(resumen)
                .totalCreditos(totalCreditos)
                .totalDebitos(totalDebitos)
                .build();
    }
}