package com.banco.bancoapp.application.service;

import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import com.banco.bancoapp.domain.model.Cliente;
import com.banco.bancoapp.domain.model.Cuenta;
import com.banco.bancoapp.domain.model.Movimiento;
import com.banco.bancoapp.domain.model.enums.TipoCuenta;
import com.banco.bancoapp.domain.model.enums.TipoMovimiento;
import com.banco.bancoapp.domain.model.valueObject.Dinero;
import com.banco.bancoapp.domain.port.out.ClienteRepositoryPort;
import com.banco.bancoapp.domain.port.out.CuentaRepositoryPort;
import com.banco.bancoapp.domain.port.out.MovimientoRepositoryPort;
import com.banco.bancoapp.infrastructure.dto.response.EstadoCuentaResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReporteService")
class ReporteServiceTest {
    @Mock
    private MovimientoRepositoryPort movimientoRepositoryPort;

    @Mock
    private ClienteRepositoryPort clienteRepositoryPort;

    @Mock
    private CuentaRepositoryPort cuentaRepositoryPort;

    @InjectMocks
    private ReporteService reporteService;

    private Cliente clienteMariana;
    private Cuenta cuentaCorriente;
    private Cuenta cuentaAhorro;
    private Movimiento movimientoCredito;
    private Movimiento movimientoDebito;

    private final LocalDate FECHA_INICIO = LocalDate.of(2022, 1, 1);
    private final LocalDate FECHA_FIN    = LocalDate.of(2022, 12, 31);

    @BeforeEach
    void setUp() {
        clienteMariana = Cliente.builder()
                .id(1L)
                .clienteId("mariana456")
                .nombre("Marianela Montalvo")
                .genero("Femenino")
                .edad(28)
                .identificacion("1002")
                .direccion("Amazonas y NNUU")
                .telefono("097548965")
                .contrasena("hashed")
                .estado(true)
                .build();

        cuentaCorriente = Cuenta.builder()
                .id(1L)
                .numeroCuenta("225487")
                .tipoCuenta(TipoCuenta.CORRIENTE)
                .saldoInicial(Dinero.de("100.00"))
                .saldoDisponible(Dinero.de("700.00"))
                .estado(true)
                .clienteId("mariana456")
                .build();

        cuentaAhorro = Cuenta.builder()
                .id(2L)
                .numeroCuenta("496825")
                .tipoCuenta(TipoCuenta.AHORRO)
                .saldoInicial(Dinero.de("540.00"))
                .saldoDisponible(Dinero.de("0.00"))
                .estado(true)
                .clienteId("mariana456")
                .build();

        movimientoCredito = Movimiento.builder()
                .id(1L)
                .fecha(LocalDateTime.of(2022, 10, 2, 0, 0))
                .tipoMovimiento(TipoMovimiento.CREDITO)
                .valor(Dinero.de("600.00"))
                .saldo(Dinero.de("700.00"))
                .numeroCuenta("225487")
                .build();

        movimientoDebito = Movimiento.builder()
                .id(2L)
                .fecha(LocalDateTime.of(2022, 8, 2, 0, 0))
                .tipoMovimiento(TipoMovimiento.DEBITO)
                .valor(Dinero.de("-540.00"))
                .saldo(Dinero.de("0.00"))
                .numeroCuenta("496825")
                .build();
    }

    @Nested
    @DisplayName("generarReporte")
    class GenerarReporte {

        @Nested
        @DisplayName("Validaciones de entrada")
        class ValidacionesDeEntrada {

            @Test
            @DisplayName("Debe lanzar ResourceNotFoundException cuando el cliente no existe")
            void debeLanzarExcepcionCuandoClienteNoExiste() {
                given(clienteRepositoryPort.findByClienteId("noexiste"))
                        .willReturn(Optional.empty());

                assertThatExceptionOfType(ResourceNotFoundException.class)
                        .isThrownBy(() -> reporteService.generarReporte(
                                "noexiste", FECHA_INICIO, FECHA_FIN))
                        .withMessageContaining("noexiste");

                then(movimientoRepositoryPort).should(never())
                        .findByClienteAndFechaRange(any(), any(), any());
            }

            @Test
            @DisplayName("Debe lanzar excepción con mensaje descriptivo")
            void debeLanzarExcepcionConMensajeDescriptivo() {
                given(clienteRepositoryPort.findByClienteId("fantasma"))
                        .willReturn(Optional.empty());

                assertThatExceptionOfType(ResourceNotFoundException.class)
                        .isThrownBy(() -> reporteService.generarReporte(
                                "fantasma", FECHA_INICIO, FECHA_FIN))
                        .withMessageContaining("Cliente")
                        .withMessageContaining("clienteId")
                        .withMessageContaining("fantasma");
            }
        }

        @Nested
        @DisplayName("Datos del reporte")
        class DatosDelReporte {

            @Test
            @DisplayName("Debe retornar clienteId y clienteNombre correctos")
            void debeRetornarDatosDelCliente() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of(movimientoCredito));
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of(cuentaCorriente));

                EstadoCuentaResponse resultado = reporteService.generarReporte(
                        "mariana456", FECHA_INICIO, FECHA_FIN);

                assertThat(resultado.getClienteId()).isEqualTo("mariana456");
                assertThat(resultado.getClienteNombre()).isEqualTo("Marianela Montalvo");
            }

            @Test
            @DisplayName("Debe retornar lista de movimientos detallada")
            void debeRetornarMovimientosDetallados() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of(movimientoCredito, movimientoDebito));
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of(cuentaCorriente, cuentaAhorro));

                EstadoCuentaResponse resultado = reporteService.generarReporte(
                        "mariana456", FECHA_INICIO, FECHA_FIN);

                assertThat(resultado.getMovimientos()).hasSize(2);
            }

            @Test
            @DisplayName("Debe mapear correctamente los campos del movimiento crédito")
            void debeMapearCorrectamenteCamposDelMovimientoCredito() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of(movimientoCredito));
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of(cuentaCorriente));

                EstadoCuentaResponse resultado = reporteService.generarReporte(
                        "mariana456", FECHA_INICIO, FECHA_FIN);

                var primerMov = resultado.getMovimientos().get(0);
                assertThat(primerMov.getCliente()).isEqualTo("Marianela Montalvo");
                assertThat(primerMov.getNumeroCuenta()).isEqualTo("225487");
                assertThat(primerMov.getTipoCuenta()).isEqualTo("CORRIENTE");
                assertThat(primerMov.getSaldoInicial())
                        .isEqualByComparingTo("100.00");
                assertThat(primerMov.getMovimiento())
                        .isEqualByComparingTo("600.00");
                assertThat(primerMov.getSaldoDisponible())
                        .isEqualByComparingTo("700.00");
                assertThat(primerMov.getEstado()).isTrue();
            }

            @Test
            @DisplayName("Debe usar N/A cuando no existe cuenta para el movimiento")
            void debeUsarNAcuandoNOExisteCuentaParaMovimiento() {
                Movimiento movimientoSinCuenta = Movimiento.builder()
                        .id(3L)
                        .fecha(LocalDateTime.now())
                        .tipoMovimiento(TipoMovimiento.CREDITO)
                        .valor(Dinero.de("100.00"))
                        .saldo(Dinero.de("100.00"))
                        .numeroCuenta("999999") // cuenta que no existe
                        .build();

                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of(movimientoSinCuenta));
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of()); // sin cuentas

                EstadoCuentaResponse resultado = reporteService.generarReporte(
                        "mariana456", FECHA_INICIO, FECHA_FIN);

                var mov = resultado.getMovimientos().get(0);
                assertThat(mov.getTipoCuenta()).isEqualTo("N/A");
                assertThat(mov.getSaldoInicial())
                        .isEqualByComparingTo(BigDecimal.ZERO);
                assertThat(mov.getEstado()).isFalse();
            }
        }

        @Nested
        @DisplayName("Resumen por cuenta")
        class ResumenPorCuenta {

            @Test
            @DisplayName("Debe generar resumen para cada cuenta del cliente")
            void debeGenerarResumenPorCuenta() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of(movimientoCredito, movimientoDebito));
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of(cuentaCorriente, cuentaAhorro));

                EstadoCuentaResponse resultado = reporteService.generarReporte(
                        "mariana456", FECHA_INICIO, FECHA_FIN);

                assertThat(resultado.getResumenCuentas()).hasSize(2);
            }

            @Test
            @DisplayName("Debe calcular totalCreditos correctamente en resumen")
            void debeCalcularTotalCreditosEnResumen() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of(movimientoCredito));
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of(cuentaCorriente));

                EstadoCuentaResponse resultado = reporteService.generarReporte(
                        "mariana456", FECHA_INICIO, FECHA_FIN);

                var resumen = resultado.getResumenCuentas().get(0);
                assertThat(resumen.getNumeroCuenta()).isEqualTo("225487");
                assertThat(resumen.getTotalCreditos())
                        .isEqualByComparingTo("600.00");
                assertThat(resumen.getTotalDebitos())
                        .isEqualByComparingTo("0.00");
            }

            @Test
            @DisplayName("Debe calcular totalDebitos correctamente en resumen")
            void debeCalcularTotalDebitosEnResumen() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of(movimientoDebito));
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of(cuentaAhorro));

                EstadoCuentaResponse resultado = reporteService.generarReporte(
                        "mariana456", FECHA_INICIO, FECHA_FIN);

                var resumen = resultado.getResumenCuentas().get(0);
                assertThat(resumen.getNumeroCuenta()).isEqualTo("496825");
                // ✅ El débito se almacena negativo pero el total debe ser positivo
                assertThat(resumen.getTotalDebitos())
                        .isEqualByComparingTo("540.00");
                assertThat(resumen.getTotalCreditos())
                        .isEqualByComparingTo("0.00");
            }

            @Test
            @DisplayName("Debe incluir saldoDisponible actual de la cuenta en resumen")
            void debeIncluirSaldoDisponibleActualEnResumen() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of(movimientoCredito));
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of(cuentaCorriente));

                EstadoCuentaResponse resultado = reporteService.generarReporte(
                        "mariana456", FECHA_INICIO, FECHA_FIN);

                var resumen = resultado.getResumenCuentas().get(0);
                assertThat(resumen.getSaldoDisponible())
                        .isEqualByComparingTo("700.00");
                assertThat(resumen.getSaldoInicial())
                        .isEqualByComparingTo("100.00");
                assertThat(resumen.getEstado()).isTrue();
            }

            @Test
            @DisplayName("Debe retornar resumen vacío cuando el cliente no tiene cuentas")
            void debeRetornarResumenVacioCuandoNoHayCuentas() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of());
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of());

                EstadoCuentaResponse resultado = reporteService.generarReporte(
                        "mariana456", FECHA_INICIO, FECHA_FIN);

                assertThat(resultado.getResumenCuentas()).isEmpty();
            }
        }

        @Nested
        @DisplayName("Totales generales")
        class TotalesGenerales {

            @Test
            @DisplayName("Debe calcular totalCreditos correctamente")
            void debeCalcularTotalCreditos() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of(movimientoCredito, movimientoDebito));
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of(cuentaCorriente, cuentaAhorro));

                EstadoCuentaResponse resultado = reporteService.generarReporte(
                        "mariana456", FECHA_INICIO, FECHA_FIN);

                assertThat(resultado.getTotalCreditos())
                        .isEqualByComparingTo("600.00");
            }

            @Test
            @DisplayName("Debe calcular totalDebitos correctamente como valor positivo")
            void debeCalcularTotalDebitosComoPositivo() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of(movimientoCredito, movimientoDebito));
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of(cuentaCorriente, cuentaAhorro));

                EstadoCuentaResponse resultado = reporteService.generarReporte(
                        "mariana456", FECHA_INICIO, FECHA_FIN);

                // ✅ Los débitos se almacenan negativos pero el total debe reportarse positivo
                assertThat(resultado.getTotalDebitos())
                        .isEqualByComparingTo("540.00");
                assertThat(resultado.getTotalDebitos().signum()).isEqualTo(1);
            }

            @Test
            @DisplayName("Debe retornar totales en cero cuando no hay movimientos")
            void debeRetornarTotalesCeroCuandoNoHayMovimientos() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of());
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of());

                EstadoCuentaResponse resultado = reporteService.generarReporte(
                        "mariana456", FECHA_INICIO, FECHA_FIN);

                assertThat(resultado.getTotalCreditos())
                        .isEqualByComparingTo(BigDecimal.ZERO);
                assertThat(resultado.getTotalDebitos())
                        .isEqualByComparingTo(BigDecimal.ZERO);
                assertThat(resultado.getMovimientos()).isEmpty();
            }

            @Test
            @DisplayName("Debe sumar correctamente múltiples créditos")
            void debeSumarMultiplesCreditos() {
                Movimiento credito2 = Movimiento.builder()
                        .id(3L)
                        .fecha(LocalDateTime.of(2022, 11, 1, 0, 0))
                        .tipoMovimiento(TipoMovimiento.CREDITO)
                        .valor(Dinero.de("150.00"))
                        .saldo(Dinero.de("850.00"))
                        .numeroCuenta("225487")
                        .build();

                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of(movimientoCredito, credito2));
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of(cuentaCorriente));

                EstadoCuentaResponse resultado = reporteService.generarReporte(
                        "mariana456", FECHA_INICIO, FECHA_FIN);

                // 600 + 150 = 750
                assertThat(resultado.getTotalCreditos())
                        .isEqualByComparingTo("750.00");
                assertThat(resultado.getTotalDebitos())
                        .isEqualByComparingTo(BigDecimal.ZERO);
            }
        }

        @Nested
        @DisplayName("Rango de fechas")
        class RangoDeFechas {

            @Test
            @DisplayName("Debe usar inicio del día para fechaInicio")
            void debeUsarInicioDeDiaParaFechaInicio() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of());
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of());

                reporteService.generarReporte("mariana456", FECHA_INICIO, FECHA_FIN);

                then(movimientoRepositoryPort).should().findByClienteAndFechaRange(
                        eq("mariana456"),
                        eq(FECHA_INICIO.atStartOfDay()),
                        eq(FECHA_FIN.atTime(23, 59, 59))
                );
            }

            @Test
            @DisplayName("Debe usar fin del día (23:59:59) para fechaFin")
            void debeUsarFinDeDiaParaFechaFin() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of());
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of());

                LocalDate fecha = LocalDate.of(2022, 6, 15);
                reporteService.generarReporte("mariana456", fecha, fecha);

                then(movimientoRepositoryPort).should().findByClienteAndFechaRange(
                        eq("mariana456"),
                        eq(fecha.atStartOfDay()),
                        eq(fecha.atTime(23, 59, 59))
                );
            }
        }

        @Nested
        @DisplayName("Interacción con repositorios")
        class InteraccionConRepositorios {

            @Test
            @DisplayName("Debe consultar cuentas del cliente para armar el mapa")
            void debeConsultarCuentasDelCliente() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of());
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of());

                reporteService.generarReporte("mariana456", FECHA_INICIO, FECHA_FIN);

                then(cuentaRepositoryPort).should(times(1))
                        .findByClienteId("mariana456");
            }

            @Test
            @DisplayName("Debe consultar movimientos en el rango de fechas")
            void debeConsultarMovimientosEnRango() {
                given(clienteRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(Optional.of(clienteMariana));
                given(movimientoRepositoryPort.findByClienteAndFechaRange(
                        eq("mariana456"), any(), any()))
                        .willReturn(List.of());
                given(cuentaRepositoryPort.findByClienteId("mariana456"))
                        .willReturn(List.of());

                reporteService.generarReporte("mariana456", FECHA_INICIO, FECHA_FIN);

                then(movimientoRepositoryPort).should(times(1))
                        .findByClienteAndFechaRange(eq("mariana456"), any(), any());
            }

            @Test
            @DisplayName("No debe consultar movimientos si el cliente no existe")
            void noDebeConsultarMovimientosSiClienteNoExiste() {
                given(clienteRepositoryPort.findByClienteId("noexiste"))
                        .willReturn(Optional.empty());

                assertThatExceptionOfType(ResourceNotFoundException.class)
                        .isThrownBy(() -> reporteService.generarReporte(
                                "noexiste", FECHA_INICIO, FECHA_FIN));

                then(movimientoRepositoryPort).should(never())
                        .findByClienteAndFechaRange(any(), any(), any());
                then(cuentaRepositoryPort).should(never())
                        .findByClienteId(any());
            }
        }
    }
}