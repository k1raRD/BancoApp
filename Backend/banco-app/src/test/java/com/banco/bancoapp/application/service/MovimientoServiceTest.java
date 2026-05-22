package com.banco.bancoapp.application.service;

import com.banco.bancoapp.domain.exception.CupoDiarioExcedidoException;
import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import com.banco.bancoapp.domain.exception.SaldoInsuficienteException;
import com.banco.bancoapp.domain.model.Cuenta;
import com.banco.bancoapp.domain.model.Movimiento;
import com.banco.bancoapp.domain.model.enums.TipoCuenta;
import com.banco.bancoapp.domain.model.enums.TipoMovimiento;
import com.banco.bancoapp.domain.model.valueObject.Dinero;
import com.banco.bancoapp.domain.port.out.CuentaRepositoryPort;
import com.banco.bancoapp.domain.port.out.MovimientoRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovimientoService")
class MovimientoServiceTest {
    @Mock
    private MovimientoRepositoryPort movimientoRepositoryPort;

    @Mock
    private CuentaRepositoryPort cuentaRepositoryPort;

    @InjectMocks
    private MovimientoService movimientoService;

    private Cuenta cuentaBase;

    @BeforeEach
    void setUp() {
        cuentaBase = Cuenta.builder()
                .id(1L)
                .numeroCuenta("478758")
                .tipoCuenta(TipoCuenta.AHORRO)
                .saldoInicial(Dinero.de("2000.00"))
                .saldoDisponible(Dinero.de("2000.00"))
                .estado(true)
                .clienteId("jose123")
                .build();
    }

    private Movimiento buildMovimiento(TipoMovimiento tipo, String valor) {
        return Movimiento.builder()
                .tipoMovimiento(tipo)
                .valor(Dinero.de(valor))
                .numeroCuenta("478758")
                .build();
    }

    @Nested
    @DisplayName("Débitos")
    class Debitos {

        @Test
        @DisplayName("Debe registrar débito y actualizar saldo correctamente")
        void debeRegistrarDebitoYActualizarSaldo() {
            Movimiento movimiento = buildMovimiento(TipoMovimiento.DEBITO, "575.00");

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));
            given(movimientoRepositoryPort.sumDebitosDiarios(eq("478758"), any())).willReturn(Dinero.CERO);
            given(cuentaRepositoryPort.save(any())).willReturn(cuentaBase);
            given(movimientoRepositoryPort.save(any())).willAnswer(inv -> inv.getArgument(0));

            Movimiento resultado = movimientoService.registrarMovimiento("478758", movimiento);

            assertThat(resultado.getValor().valor()).isEqualByComparingTo("-575.00");

            assertThat(resultado.getSaldo().valor()).isEqualByComparingTo("1425.00");
        }

        @Test
        @DisplayName("Debe lanzar SaldoInsuficienteException cuando saldo es cero")
        void debeLanzarExcepcionCuandoSaldoEsCero() {
            cuentaBase.setSaldoDisponible(Dinero.CERO);
            Movimiento movimiento = buildMovimiento(TipoMovimiento.DEBITO, "100.00");

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));

            assertThatExceptionOfType(SaldoInsuficienteException.class)
                    .isThrownBy(() -> movimientoService.registrarMovimiento("478758", movimiento))
                    .withMessage("Saldo no disponible");

            then(movimientoRepositoryPort).should(never()).save(any());
        }

        @Test
        @DisplayName("Debe lanzar SaldoInsuficienteException cuando saldo es insuficiente")
        void debeLanzarExcepcionCuandoSaldoEsInsuficiente() {
            cuentaBase.setSaldoDisponible(Dinero.de("50.00"));
            Movimiento movimiento = buildMovimiento(TipoMovimiento.DEBITO, "100.00");

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));

            assertThatExceptionOfType(SaldoInsuficienteException.class)
                    .isThrownBy(() -> movimientoService.registrarMovimiento("478758", movimiento));
        }

        @Test
        @DisplayName("Debe lanzar CupoDiarioExcedidoException cuando supera límite diario")
        void debeLanzarExcepcionCuandoSuperaLimiteDiario() {
            Movimiento movimiento = buildMovimiento(TipoMovimiento.DEBITO, "300.00");

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));
            given(movimientoRepositoryPort.sumDebitosDiarios(eq("478758"), any())).willReturn(Dinero.de("800.00"));

            assertThatExceptionOfType(CupoDiarioExcedidoException.class)
                    .isThrownBy(() -> movimientoService.registrarMovimiento("478758", movimiento))
                    .withMessage("Cupo diario Excedido");

            then(movimientoRepositoryPort).should(never()).save(any());
        }

        @Test
        @DisplayName("Debe permitir débito exactamente en el límite diario")
        void debePermitirDebitoEnElLimiteDiario() {
            Movimiento movimiento = buildMovimiento(TipoMovimiento.DEBITO, "300.00");

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));
            given(movimientoRepositoryPort.sumDebitosDiarios(eq("478758"), any())).willReturn(Dinero.de("700.00"));
            given(cuentaRepositoryPort.save(any())).willReturn(cuentaBase);
            given(movimientoRepositoryPort.save(any())).willAnswer(inv -> inv.getArgument(0));

            assertThatNoException()
                    .isThrownBy(() -> movimientoService.registrarMovimiento("478758", movimiento));
        }
    }

    @Nested
    @DisplayName("Créditos")
    class Creditos {

        @Test
        @DisplayName("Debe registrar crédito y aumentar saldo correctamente")
        void debeRegistrarCreditoYAumentarSaldo() {
            Movimiento movimiento = buildMovimiento(TipoMovimiento.CREDITO, "600.00");

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));
            given(cuentaRepositoryPort.save(any())).willReturn(cuentaBase);
            given(movimientoRepositoryPort.save(any())).willAnswer(inv -> inv.getArgument(0));

            Movimiento resultado = movimientoService.registrarMovimiento("478758", movimiento);

            assertThat(resultado.getValor().valor()).isEqualByComparingTo("600.00");

            assertThat(resultado.getSaldo().valor()).isEqualByComparingTo("2600.00");
        }

        @Test
        @DisplayName("Crédito no debe verificar cupo diario")
        void creditoNoDebeVerificarCupoDiario() {
            Movimiento movimiento = buildMovimiento(TipoMovimiento.CREDITO, "5000.00");

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));
            given(cuentaRepositoryPort.save(any())).willReturn(cuentaBase);
            given(movimientoRepositoryPort.save(any())).willAnswer(inv -> inv.getArgument(0));

            assertThatNoException()
                    .isThrownBy(() -> movimientoService.registrarMovimiento("478758", movimiento));

            then(movimientoRepositoryPort).should(never())
                    .sumDebitosDiarios(any(), any());
        }
    }

    @Nested
    @DisplayName("Validaciones generales")
    class Validaciones {

        @Test
        @DisplayName("Debe lanzar ResourceNotFoundException cuando cuenta no existe")
        void debeLanzarExcepcionCuandoCuentaNoExiste() {
            Movimiento movimiento = buildMovimiento(TipoMovimiento.DEBITO, "100.00");

            given(cuentaRepositoryPort.findByNumeroCuenta("999999")).willReturn(Optional.empty());

            assertThatExceptionOfType(ResourceNotFoundException.class)
                    .isThrownBy(() -> movimientoService.registrarMovimiento("999999", movimiento))
                    .withMessageContaining("999999");
        }

        @Test
        @DisplayName("Debe capturar la cuenta guardada con el saldo correcto")
        void debePersistirCuentaConNuevoSaldo() {
            Movimiento movimiento = buildMovimiento(TipoMovimiento.DEBITO, "500.00");
            ArgumentCaptor<Cuenta> cuentaCaptor = ArgumentCaptor.forClass(Cuenta.class);

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));
            given(movimientoRepositoryPort.sumDebitosDiarios(eq("478758"), any())).willReturn(Dinero.CERO);
            given(cuentaRepositoryPort.save(cuentaCaptor.capture())).willReturn(cuentaBase);
            given(movimientoRepositoryPort.save(any())).willAnswer(inv -> inv.getArgument(0));

            movimientoService.registrarMovimiento("478758", movimiento);

            Cuenta cuentaPersistida = cuentaCaptor.getValue();
            assertThat(cuentaPersistida.getSaldoDisponible().valor()).isEqualByComparingTo("1500.00");
        }
    }
}