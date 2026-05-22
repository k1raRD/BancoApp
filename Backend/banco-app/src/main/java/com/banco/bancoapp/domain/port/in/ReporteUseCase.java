package com.banco.bancoapp.domain.port.in;

import com.banco.bancoapp.infrastructure.dto.response.EstadoCuentaResponse;

import java.time.LocalDate;

public interface ReporteUseCase {
    EstadoCuentaResponse generarReporte(String clienteId, LocalDate fechaInicio, LocalDate fechaFin);
}
