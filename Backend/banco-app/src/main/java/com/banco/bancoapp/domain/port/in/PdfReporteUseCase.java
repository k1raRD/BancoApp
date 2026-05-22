package com.banco.bancoapp.domain.port.in;

import com.banco.bancoapp.infrastructure.dto.response.EstadoCuentaResponse;

public interface PdfReporteUseCase {
    byte[] generarPdf(EstadoCuentaResponse reporte);
}
