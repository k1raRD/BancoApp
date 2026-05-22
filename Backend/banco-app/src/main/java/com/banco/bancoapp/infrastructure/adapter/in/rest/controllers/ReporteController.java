package com.banco.bancoapp.infrastructure.adapter.in.rest.controllers;

import com.banco.bancoapp.domain.port.in.PdfReporteUseCase;
import com.banco.bancoapp.domain.port.in.ReporteUseCase;
import com.banco.bancoapp.infrastructure.dto.response.ApiResponse;
import com.banco.bancoapp.infrastructure.dto.response.EstadoCuentaResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Base64;

@Slf4j
@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteUseCase reporteUseCase;
    private final PdfReporteUseCase pdfReporteUseCase;

    /**
     * GET /api/reportes?fecha=2022-01-01,2022-12-31&cliente=jose123
     * Devuelve JSON con movimientos, resumen por cuenta y PDF en base64
     */
    @GetMapping
    public ApiResponse<EstadoCuentaResponse> generarReporte(@RequestParam("fecha")   String rangoFechas,
                                                            @RequestParam("cliente") String clienteId) {

        log.info("GET /reportes - cliente: {}, rango: {}", clienteId, rangoFechas);

        String[] fechas     = rangoFechas.split(",");
        LocalDate fechaInicio = LocalDate.parse(fechas[0].trim());
        LocalDate fechaFin    = LocalDate.parse(fechas[1].trim());

        EstadoCuentaResponse reporte = reporteUseCase.generarReporte(clienteId, fechaInicio, fechaFin);

        byte[] pdf = pdfReporteUseCase.generarPdf(reporte);
        reporte.setPdfBase64(Base64.getEncoder().encodeToString(pdf));

        return ApiResponse.ok(reporte);
    }

    /**
     * GET /api/reportes/pdf?fecha=2022-01-01,2022-12-31&cliente=jose123
     * Descarga directa del PDF
     */
    @GetMapping("/pdf")
    public ResponseEntity<byte[]> descargarPdf(@RequestParam("fecha")   String rangoFechas,
                                               @RequestParam("cliente") String clienteId) {

        log.info("GET /reportes/pdf - cliente: {}", clienteId);

        String[] fechas      = rangoFechas.split(",");
        LocalDate fechaInicio = LocalDate.parse(fechas[0].trim());
        LocalDate fechaFin    = LocalDate.parse(fechas[1].trim());

        EstadoCuentaResponse reporte = reporteUseCase.generarReporte(clienteId, fechaInicio, fechaFin);

        byte[] pdf = pdfReporteUseCase.generarPdf(reporte);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_" + clienteId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
