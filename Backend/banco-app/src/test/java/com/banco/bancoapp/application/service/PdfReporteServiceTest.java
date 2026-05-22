package com.banco.bancoapp.application.service;

import com.banco.bancoapp.infrastructure.dto.response.EstadoCuentaResponse;
import com.banco.bancoapp.infrastructure.dto.response.ReporteResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("PdfReporteService")
class PdfReporteServiceTest {

    private PdfReporteService pdfReporteService;

    private EstadoCuentaResponse reporteCompleto;
    private EstadoCuentaResponse reporteVacio;
    private EstadoCuentaResponse reporteConDebitos;

    @BeforeEach
    void setUp() {
        pdfReporteService = new PdfReporteService();
        reporteCompleto = EstadoCuentaResponse.builder()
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
                                .build(),
                        ReporteResponse.builder()
                                .fecha(LocalDateTime.of(2022, 8, 2, 0, 0))
                                .cliente("Marianela Montalvo")
                                .numeroCuenta("496825")
                                .tipoCuenta("AHORRO")
                                .saldoInicial(new BigDecimal("540.00"))
                                .estado(true)
                                .movimiento(new BigDecimal("-540.00"))
                                .saldoDisponible(new BigDecimal("0.00"))
                                .build()
                ))
                .resumenCuentas(List.of(
                        EstadoCuentaResponse.ResumenCuenta.builder()
                                .numeroCuenta("225487")
                                .tipoCuenta("CORRIENTE")
                                .saldoInicial(new BigDecimal("100.00"))
                                .saldoDisponible(new BigDecimal("700.00"))
                                .totalCreditos(new BigDecimal("600.00"))
                                .totalDebitos(new BigDecimal("0.00"))
                                .estado(true)
                                .build(),
                        EstadoCuentaResponse.ResumenCuenta.builder()
                                .numeroCuenta("496825")
                                .tipoCuenta("AHORRO")
                                .saldoInicial(new BigDecimal("540.00"))
                                .saldoDisponible(new BigDecimal("0.00"))
                                .totalCreditos(new BigDecimal("0.00"))
                                .totalDebitos(new BigDecimal("540.00"))
                                .estado(false)
                                .build()
                ))
                .totalCreditos(new BigDecimal("600.00"))
                .totalDebitos(new BigDecimal("540.00"))
                .build();

        reporteVacio = EstadoCuentaResponse.builder()
                .clienteId("jose123")
                .clienteNombre("Jose Lema")
                .movimientos(List.of())
                .resumenCuentas(List.of())
                .totalCreditos(BigDecimal.ZERO)
                .totalDebitos(BigDecimal.ZERO)
                .build();

        reporteConDebitos = EstadoCuentaResponse.builder()
                .clienteId("juan789")
                .clienteNombre("Juan Osorio")
                .movimientos(List.of(
                        ReporteResponse.builder()
                                .fecha(LocalDateTime.of(2022, 5, 10, 14, 30))
                                .cliente("Juan Osorio")
                                .numeroCuenta("495878")
                                .tipoCuenta("AHORRO")
                                .saldoInicial(new BigDecimal("1000.00"))
                                .estado(true)
                                .movimiento(new BigDecimal("-575.00"))
                                .saldoDisponible(new BigDecimal("425.00"))
                                .build()
                ))
                .resumenCuentas(List.of(
                        EstadoCuentaResponse.ResumenCuenta.builder()
                                .numeroCuenta("495878")
                                .tipoCuenta("AHORRO")
                                .saldoInicial(new BigDecimal("1000.00"))
                                .saldoDisponible(new BigDecimal("425.00"))
                                .totalCreditos(BigDecimal.ZERO)
                                .totalDebitos(new BigDecimal("575.00"))
                                .estado(true)
                                .build()
                ))
                .totalCreditos(BigDecimal.ZERO)
                .totalDebitos(new BigDecimal("575.00"))
                .build();
    }

    @Nested
    @DisplayName("generarPdf")
    class GenerarPdf {

        @Test
        @DisplayName("Debe retornar un array de bytes no vacío con reporte completo")
        void debeRetornarBytesNoVaciosConReporteCompleto() {
            byte[] resultado = pdfReporteService.generarPdf(reporteCompleto);

            assertThat(resultado).isNotNull();
            assertThat(resultado.length).isGreaterThan(0);
        }

        @Test
        @DisplayName("Debe retornar un PDF válido — comienza con la firma %PDF")
        void debeRetornarPdfValido() {
            byte[] resultado = pdfReporteService.generarPdf(reporteCompleto);

            // Todo PDF válido comienza con "%PDF"
            String firma = new String(resultado, 0, 4);
            assertThat(firma).isEqualTo("%PDF");
        }

        @Test
        @DisplayName("Debe generar PDF con reporte vacío sin lanzar excepción")
        void debeGenerarPdfConReporteVacio() {
            assertThatNoException()
                    .isThrownBy(() -> pdfReporteService.generarPdf(reporteVacio));
        }

        @Test
        @DisplayName("Debe retornar bytes no vacíos con reporte vacío")
        void debeRetornarBytesConReporteVacio() {
            byte[] resultado = pdfReporteService.generarPdf(reporteVacio);

            assertThat(resultado).isNotNull();
            assertThat(resultado.length).isGreaterThan(0);
        }

        @Test
        @DisplayName("Debe generar PDF con solo débitos sin lanzar excepción")
        void debeGenerarPdfConSoloDebitos() {
            assertThatNoException()
                    .isThrownBy(() -> pdfReporteService.generarPdf(reporteConDebitos));
        }

        @Test
        @DisplayName("PDF con reporte completo debe ser mayor que PDF vacío")
        void pdfCompletoDebeTenerMasByteQueVacio() {
            byte[] pdfCompleto = pdfReporteService.generarPdf(reporteCompleto);
            byte[] pdfVacio    = pdfReporteService.generarPdf(reporteVacio);

            assertThat(pdfCompleto.length).isGreaterThan(pdfVacio.length);
        }

        @Test
        @DisplayName("Debe generar PDF con múltiples cuentas en resumen")
        void debeGenerarPdfConMultiplesCuentas() {
            EstadoCuentaResponse reporteMultiple = EstadoCuentaResponse.builder()
                    .clienteId("mariana456")
                    .clienteNombre("Marianela Montalvo")
                    .movimientos(List.of(
                            buildMovimiento("225487", "CORRIENTE", "600.00", "700.00"),
                            buildMovimiento("496825", "AHORRO", "-540.00", "0.00"),
                            buildMovimiento("225487", "CORRIENTE", "100.00", "800.00")
                    ))
                    .resumenCuentas(List.of(
                            buildResumen("225487", "CORRIENTE", "700.00", "800.00", "700.00", "0.00", true),
                            buildResumen("496825", "AHORRO", "540.00", "0.00", "0.00", "540.00", false)
                    ))
                    .totalCreditos(new BigDecimal("700.00"))
                    .totalDebitos(new BigDecimal("540.00"))
                    .build();

            byte[] resultado = pdfReporteService.generarPdf(reporteMultiple);

            assertThat(resultado).isNotNull();
            assertThat(new String(resultado, 0, 4)).isEqualTo("%PDF");
        }

        @Test
        @DisplayName("Debe generar PDFs diferentes para clientes distintos")
        void debeGenerarPdfsDiferentesParaClientesDistintos() {
            byte[] pdfMariana = pdfReporteService.generarPdf(reporteCompleto);
            byte[] pdfJuan    = pdfReporteService.generarPdf(reporteConDebitos);

            assertThat(pdfMariana).isNotEqualTo(pdfJuan);
        }

        @Test
        @DisplayName("Debe incluir cuenta inactiva en el PDF sin error")
        void debeIncluirCuentaInactivaSinError() {
            EstadoCuentaResponse reporteConInactiva = EstadoCuentaResponse.builder()
                    .clienteId("test123")
                    .clienteNombre("Test Usuario")
                    .movimientos(List.of(
                            ReporteResponse.builder()
                                    .fecha(LocalDateTime.now())
                                    .cliente("Test Usuario")
                                    .numeroCuenta("111111")
                                    .tipoCuenta("AHORRO")
                                    .saldoInicial(new BigDecimal("500.00"))
                                    .estado(false)
                                    .movimiento(new BigDecimal("-100.00"))
                                    .saldoDisponible(new BigDecimal("400.00"))
                                    .build()
                    ))
                    .resumenCuentas(List.of(
                            buildResumen("111111", "AHORRO", "500.00", "400.00", "0.00", "100.00", false)
                    ))
                    .totalCreditos(BigDecimal.ZERO)
                    .totalDebitos(new BigDecimal("100.00"))
                    .build();

            assertThatNoException()
                    .isThrownBy(() -> pdfReporteService.generarPdf(reporteConInactiva));
        }

        @Test
        @DisplayName("Debe lanzar RuntimeException cuando ocurre un error interno")
        void debeLanzarRuntimeExceptionEnError() {
            EstadoCuentaResponse reporteNulo = EstadoCuentaResponse.builder()
                    .clienteId(null)
                    .clienteNombre(null)
                    .movimientos(null)
                    .resumenCuentas(null)
                    .totalCreditos(null)
                    .totalDebitos(null)
                    .build();

            assertThatExceptionOfType(RuntimeException.class)
                    .isThrownBy(() -> pdfReporteService.generarPdf(reporteNulo))
                    .withMessageContaining("Error al generar el PDF");
        }

        @Test
        @DisplayName("Debe generar PDF con valores de saldo en cero")
        void debeGenerarPdfConSaldosCero() {
            EstadoCuentaResponse reporteSaldoCero = EstadoCuentaResponse.builder()
                    .clienteId("juan789")
                    .clienteNombre("Juan Osorio")
                    .movimientos(List.of(
                            ReporteResponse.builder()
                                    .fecha(LocalDateTime.of(2022, 3, 1, 10, 0))
                                    .cliente("Juan Osorio")
                                    .numeroCuenta("495878")
                                    .tipoCuenta("AHORRO")
                                    .saldoInicial(BigDecimal.ZERO)
                                    .estado(true)
                                    .movimiento(BigDecimal.ZERO)
                                    .saldoDisponible(BigDecimal.ZERO)
                                    .build()
                    ))
                    .resumenCuentas(List.of(
                            buildResumen("495878", "AHORRO", "0.00", "0.00", "0.00", "0.00", true)
                    ))
                    .totalCreditos(BigDecimal.ZERO)
                    .totalDebitos(BigDecimal.ZERO)
                    .build();

            byte[] resultado = pdfReporteService.generarPdf(reporteSaldoCero);

            assertThat(resultado).isNotNull();
            assertThat(new String(resultado, 0, 4)).isEqualTo("%PDF");
        }
    }

    private ReporteResponse buildMovimiento(
            String numeroCuenta, String tipoCuenta,
            String movimiento, String saldoDisponible) {
        return ReporteResponse.builder()
                .fecha(LocalDateTime.of(2022, 10, 2, 0, 0))
                .cliente("Marianela Montalvo")
                .numeroCuenta(numeroCuenta)
                .tipoCuenta(tipoCuenta)
                .saldoInicial(new BigDecimal("100.00"))
                .estado(true)
                .movimiento(new BigDecimal(movimiento))
                .saldoDisponible(new BigDecimal(saldoDisponible))
                .build();
    }

    private EstadoCuentaResponse.ResumenCuenta buildResumen(
            String numeroCuenta, String tipoCuenta,
            String saldoInicial, String saldoDisponible,
            String totalCreditos, String totalDebitos,
            boolean estado) {
        return EstadoCuentaResponse.ResumenCuenta.builder()
                .numeroCuenta(numeroCuenta)
                .tipoCuenta(tipoCuenta)
                .saldoInicial(new BigDecimal(saldoInicial))
                .saldoDisponible(new BigDecimal(saldoDisponible))
                .totalCreditos(new BigDecimal(totalCreditos))
                .totalDebitos(new BigDecimal(totalDebitos))
                .estado(estado)
                .build();
    }
}