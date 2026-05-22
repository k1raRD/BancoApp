package com.banco.bancoapp.infrastructure.adapter.in.rest.controllers;

import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import com.banco.bancoapp.domain.port.in.ReporteUseCase;
import com.banco.bancoapp.infrastructure.dto.response.EstadoCuentaResponse;
import com.banco.bancoapp.infrastructure.dto.response.ReporteResponse;
import com.banco.bancoapp.application.service.PdfReporteService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReporteController.class)
@DisplayName("ReporteController")
class ReporteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ReporteUseCase reporteUseCase;

    @MockitoBean
    private PdfReporteService pdfReporteService;

    private EstadoCuentaResponse estadoCuentaBase;
    private final byte[] pdfBytes = "%PDF-mock-content".getBytes();

    @BeforeEach
    void setUp() {
        estadoCuentaBase = EstadoCuentaResponse.builder()
                .clienteId("mariana456")
                .clienteNombre("Marianela Montalvo")
                .movimientos(List.of(
                        ReporteResponse.builder()
                                .fecha(LocalDateTime.of(2022, 10, 2, 0, 0))
                                .cliente("Marianela Montalvo")
                                .numeroCuenta("225487")
                                .tipoCuenta("CORRIENTE")
                                .saldoInicial(new BigDecimal("100.00"))
                                .estado(true)
                                .movimiento(new BigDecimal("600.00"))
                                .saldoDisponible(new BigDecimal("700.00"))
                                .build()
                ))
                .resumenCuentas(List.of())
                .totalCreditos(new BigDecimal("600.00"))
                .totalDebitos(BigDecimal.ZERO)
                .build();
    }

    @Nested
    @DisplayName("GET /api/reportes")
    class GetReporte {

        @Test
        @DisplayName("Debe retornar estado de cuenta con status 200")
        void debeRetornarEstadoDeCuenta() throws Exception {
            given(reporteUseCase.generarReporte(
                    eq("mariana456"), any(), any()))
                    .willReturn(estadoCuentaBase);
            given(pdfReporteService.generarPdf(any()))
                    .willReturn(pdfBytes);

            mockMvc.perform(get("/api/reportes")
                            .param("fecha", "2022-01-01,2022-12-31")
                            .param("cliente", "mariana456"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.clienteId").value("mariana456"))
                    .andExpect(jsonPath("$.data.clienteNombre").value("Marianela Montalvo"))
                    .andExpect(jsonPath("$.data.totalCreditos").value(600.00))
                    .andExpect(jsonPath("$.data.movimientos").isArray())
                    .andExpect(jsonPath("$.data.movimientos[0].numeroCuenta").value("225487"));
        }

        @Test
        @DisplayName("Debe incluir pdfBase64 en la respuesta")
        void debeIncluirPdfBase64EnRespuesta() throws Exception {
            given(reporteUseCase.generarReporte(any(), any(), any()))
                    .willReturn(estadoCuentaBase);
            given(pdfReporteService.generarPdf(any()))
                    .willReturn(pdfBytes);

            mockMvc.perform(get("/api/reportes")
                            .param("fecha", "2022-01-01,2022-12-31")
                            .param("cliente", "mariana456"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.pdfBase64").isNotEmpty());
        }

        @Test
        @DisplayName("Debe parsear correctamente el rango de fechas")
        void debeParsearCorrectamenteRangoDeFechas() throws Exception {
            given(reporteUseCase.generarReporte(any(), any(), any()))
                    .willReturn(estadoCuentaBase);
            given(pdfReporteService.generarPdf(any())).willReturn(pdfBytes);

            mockMvc.perform(get("/api/reportes")
                            .param("fecha", "2022-01-01,2022-12-31")
                            .param("cliente", "mariana456"))
                    .andExpect(status().isOk());

            then(reporteUseCase).should().generarReporte(
                    eq("mariana456"),
                    eq(java.time.LocalDate.of(2022, 1, 1)),
                    eq(java.time.LocalDate.of(2022, 12, 31))
            );
        }

        @Test
        @DisplayName("Debe retornar 404 cuando el cliente no existe")
        void debeRetornar404CuandoClienteNoExiste() throws Exception {
            given(reporteUseCase.generarReporte(any(), any(), any()))
                    .willThrow(new ResourceNotFoundException(
                            "Cliente", "clienteId", "noexiste"));

            mockMvc.perform(get("/api/reportes")
                            .param("fecha", "2022-01-01,2022-12-31")
                            .param("cliente", "noexiste"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false));
        }

        @Test
        @DisplayName("Debe retornar reporte vacío cuando no hay movimientos")
        void debeRetornarReporteVacioCuandoNoHayMovimientos() throws Exception {
            EstadoCuentaResponse reporteVacio = EstadoCuentaResponse.builder()
                    .clienteId("jose123")
                    .clienteNombre("Jose Lema")
                    .movimientos(List.of())
                    .resumenCuentas(List.of())
                    .totalCreditos(BigDecimal.ZERO)
                    .totalDebitos(BigDecimal.ZERO)
                    .build();

            given(reporteUseCase.generarReporte(any(), any(), any()))
                    .willReturn(reporteVacio);
            given(pdfReporteService.generarPdf(any())).willReturn(pdfBytes);

            mockMvc.perform(get("/api/reportes")
                            .param("fecha", "2022-01-01,2022-12-31")
                            .param("cliente", "jose123"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.movimientos").isEmpty())
                    .andExpect(jsonPath("$.data.totalCreditos").value(0));
        }
    }

    @Nested
    @DisplayName("GET /api/reportes/pdf")
    class GetPdf {

        @Test
        @DisplayName("Debe retornar PDF como bytes con content-type application/pdf")
        void debeRetornarPdfComoBytesConContentType() throws Exception {
            given(reporteUseCase.generarReporte(any(), any(), any()))
                    .willReturn(estadoCuentaBase);
            given(pdfReporteService.generarPdf(any())).willReturn(pdfBytes);

            mockMvc.perform(get("/api/reportes/pdf")
                            .param("fecha", "2022-01-01,2022-12-31")
                            .param("cliente", "mariana456"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_PDF));
        }

        @Test
        @DisplayName("Debe incluir Content-Disposition con nombre de archivo")
        void debeIncluirContentDisposition() throws Exception {
            given(reporteUseCase.generarReporte(any(), any(), any()))
                    .willReturn(estadoCuentaBase);
            given(pdfReporteService.generarPdf(any())).willReturn(pdfBytes);

            mockMvc.perform(get("/api/reportes/pdf")
                            .param("fecha", "2022-01-01,2022-12-31")
                            .param("cliente", "mariana456"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Content-Disposition",
                            "attachment; filename=reporte_mariana456.pdf"));
        }

        @Test
        @DisplayName("Debe retornar 404 cuando el cliente no existe en descarga PDF")
        void debeRetornar404EnDescargaPdfCuandoClienteNoExiste() throws Exception {
            given(reporteUseCase.generarReporte(any(), any(), any()))
                    .willThrow(new ResourceNotFoundException(
                            "Cliente", "clienteId", "noexiste"));

            mockMvc.perform(get("/api/reportes/pdf")
                            .param("fecha", "2022-01-01,2022-12-31")
                            .param("cliente", "noexiste"))
                    .andExpect(status().isNotFound());
        }
    }
}