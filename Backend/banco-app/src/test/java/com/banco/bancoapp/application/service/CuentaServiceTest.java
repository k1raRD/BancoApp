package com.banco.bancoapp.application.service;

import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import com.banco.bancoapp.domain.model.Cuenta;
import com.banco.bancoapp.domain.model.enums.TipoCuenta;
import com.banco.bancoapp.domain.model.valueObject.Dinero;
import com.banco.bancoapp.domain.port.out.ClienteRepositoryPort;
import com.banco.bancoapp.domain.port.out.CuentaRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CuentaService")
class CuentaServiceTest {

    @Mock
    private CuentaRepositoryPort cuentaRepositoryPort;

    @Mock
    private ClienteRepositoryPort clienteRepositoryPort;

    @InjectMocks
    private CuentaService cuentaService;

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

    @Nested
    @DisplayName("crearCuenta")
    class CrearCuenta {

        @Test
        @DisplayName("Debe crear cuenta exitosamente cuando cliente existe y número no está duplicado")
        void debeCrearCuentaExitosamente() {
            given(clienteRepositoryPort.existsByClienteId("jose123")).willReturn(true);
            given(cuentaRepositoryPort.existsByNumeroCuenta("478758")).willReturn(false);
            given(cuentaRepositoryPort.save(any(Cuenta.class))).willReturn(cuentaBase);

            Cuenta resultado = cuentaService.crearCuenta(cuentaBase);

            assertThat(resultado).isNotNull();
            assertThat(resultado.getNumeroCuenta()).isEqualTo("478758");
            assertThat(resultado.getClienteId()).isEqualTo("jose123");

            then(cuentaRepositoryPort).should(times(1)).save(any(Cuenta.class));
        }

        @Test
        @DisplayName("Debe asignar saldoDisponible igual al saldoInicial al crear")
        void debeAsignarSaldoDisponibleIgualAlSaldoInicial() {
            ArgumentCaptor<Cuenta> cuentaCaptor = ArgumentCaptor.forClass(Cuenta.class);

            Cuenta cuentaNueva = Cuenta.builder()
                    .numeroCuenta("585545")
                    .tipoCuenta(TipoCuenta.CORRIENTE)
                    .saldoInicial(Dinero.de("1000.00"))
                    .estado(true)
                    .clienteId("jose123")
                    .build();

            given(clienteRepositoryPort.existsByClienteId("jose123")).willReturn(true);
            given(cuentaRepositoryPort.existsByNumeroCuenta("585545")).willReturn(false);
            given(cuentaRepositoryPort.save(cuentaCaptor.capture())).willReturn(cuentaNueva);

            cuentaService.crearCuenta(cuentaNueva);

            Cuenta cuentaPersistida = cuentaCaptor.getValue();
            assertThat(cuentaPersistida.getSaldoDisponible().valor())
                    .isEqualByComparingTo(cuentaPersistida.getSaldoInicial().valor());
        }

        @Test
        @DisplayName("Debe lanzar ResourceNotFoundException cuando el cliente no existe")
        void debeLanzarExcepcionCuandoClienteNoExiste() {
            given(clienteRepositoryPort.existsByClienteId("noexiste")).willReturn(false);

            cuentaBase.setClienteId("noexiste");

            assertThatExceptionOfType(ResourceNotFoundException.class)
                    .isThrownBy(() -> cuentaService.crearCuenta(cuentaBase))
                    .withMessageContaining("noexiste");

            then(cuentaRepositoryPort).should(never()).save(any());
        }

        @Test
        @DisplayName("Debe lanzar IllegalArgumentException cuando el número de cuenta ya existe")
        void debeLanzarExcepcionCuandoNumeroCuentaDuplicado() {
            given(clienteRepositoryPort.existsByClienteId("jose123")).willReturn(true);
            given(cuentaRepositoryPort.existsByNumeroCuenta("478758")).willReturn(true);

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> cuentaService.crearCuenta(cuentaBase))
                    .withMessageContaining("478758");

            then(cuentaRepositoryPort).should(never()).save(any());
        }

        @Test
        @DisplayName("Debe validar el cliente antes de verificar duplicado de número")
        void debeValidarClienteAntesQueNumeroCuenta() {
            given(clienteRepositoryPort.existsByClienteId("noexiste")).willReturn(false);
            cuentaBase.setClienteId("noexiste");

            assertThatExceptionOfType(ResourceNotFoundException.class)
                    .isThrownBy(() -> cuentaService.crearCuenta(cuentaBase));

            then(cuentaRepositoryPort).should(never()).existsByNumeroCuenta(any());
        }

        @Test
        @DisplayName("Debe crear cuenta con saldo inicial cero")
        void debeCrearCuentaConSaldoCero() {
            Cuenta cuentaSaldoCero = Cuenta.builder()
                    .numeroCuenta("495878")
                    .tipoCuenta(TipoCuenta.AHORRO)
                    .saldoInicial(Dinero.CERO)
                    .estado(true)
                    .clienteId("juan789")
                    .build();

            ArgumentCaptor<Cuenta> captor = ArgumentCaptor.forClass(Cuenta.class);

            given(clienteRepositoryPort.existsByClienteId("juan789")).willReturn(true);
            given(cuentaRepositoryPort.existsByNumeroCuenta("495878")).willReturn(false);
            given(cuentaRepositoryPort.save(captor.capture())).willReturn(cuentaSaldoCero);

            cuentaService.crearCuenta(cuentaSaldoCero);

            assertThat(captor.getValue().getSaldoDisponible().esCero()).isTrue();
        }
    }

    @Nested
    @DisplayName("obtenerCuentaPorNumero")
    class ObtenerCuentaPorNumero {

        @Test
        @DisplayName("Debe retornar cuenta cuando existe")
        void debeRetornarCuentaCuandoExiste() {
            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));

            Cuenta resultado = cuentaService.obtenerCuentaPorNumero("478758");

            assertThat(resultado.getNumeroCuenta()).isEqualTo("478758");
            assertThat(resultado.getTipoCuenta()).isEqualTo(TipoCuenta.AHORRO);
            assertThat(resultado.getSaldoDisponible().valor()).isEqualByComparingTo("2000.00");
        }

        @Test
        @DisplayName("Debe lanzar ResourceNotFoundException cuando no existe")
        void debeLanzarExcepcionCuandoNoExiste() {
            given(cuentaRepositoryPort.findByNumeroCuenta("999999")).willReturn(Optional.empty());

            assertThatExceptionOfType(ResourceNotFoundException.class)
                    .isThrownBy(() -> cuentaService.obtenerCuentaPorNumero("999999"))
                    .withMessageContaining("999999");
        }

        @Test
        @DisplayName("Debe lanzar excepción con mensaje descriptivo")
        void debeLanzarExcepcionConMensajeDescriptivo() {
            given(cuentaRepositoryPort.findByNumeroCuenta("111111")).willReturn(Optional.empty());

            assertThatExceptionOfType(ResourceNotFoundException.class)
                    .isThrownBy(() -> cuentaService.obtenerCuentaPorNumero("111111"))
                    .withMessageContaining("Cuenta")
                    .withMessageContaining("numeroCuenta")
                    .withMessageContaining("111111");
        }
    }

    @Nested
    @DisplayName("obtenerTodasLasCuentas")
    class ObtenerTodasLasCuentas {

        @Test
        @DisplayName("Debe retornar lista con todas las cuentas")
        void debeRetornarListaDeCuentas() {
            Cuenta otraCuenta = Cuenta.builder()
                    .id(2L)
                    .numeroCuenta("225487")
                    .tipoCuenta(TipoCuenta.CORRIENTE)
                    .saldoInicial(Dinero.de("100.00"))
                    .saldoDisponible(Dinero.de("100.00"))
                    .estado(true)
                    .clienteId("mariana456")
                    .build();

            given(cuentaRepositoryPort.findAll())
                    .willReturn(List.of(cuentaBase, otraCuenta));

            List<Cuenta> resultado = cuentaService.obtenerTodasLasCuentas();

            assertThat(resultado).hasSize(2);
            assertThat(resultado)
                    .extracting(Cuenta::getNumeroCuenta)
                    .containsExactly("478758", "225487");
        }

        @Test
        @DisplayName("Debe retornar lista vacía cuando no hay cuentas")
        void debeRetornarListaVacia() {
            given(cuentaRepositoryPort.findAll()).willReturn(List.of());

            assertThat(cuentaService.obtenerTodasLasCuentas()).isEmpty();
        }

        @Test
        @DisplayName("Debe delegar al repositorio sin lógica adicional")
        void debeDelegarAlRepositorio() {
            given(cuentaRepositoryPort.findAll()).willReturn(List.of(cuentaBase));

            cuentaService.obtenerTodasLasCuentas();

            then(cuentaRepositoryPort).should(times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("actualizarCuenta")
    class ActualizarCuenta {

        @Test
        @DisplayName("Debe actualizar cuenta y preservar el id existente")
        void debeActualizarCuentaYPreservarId() {
            Cuenta cuentaActualizada = Cuenta.builder()
                    .numeroCuenta("478758")
                    .tipoCuenta(TipoCuenta.CORRIENTE)
                    .saldoInicial(Dinero.de("3000.00"))
                    .saldoDisponible(Dinero.de("3000.00"))
                    .estado(true)
                    .clienteId("jose123")
                    .build();

            ArgumentCaptor<Cuenta> captor = ArgumentCaptor.forClass(Cuenta.class);

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));
            given(cuentaRepositoryPort.save(captor.capture())).willReturn(cuentaActualizada);

            cuentaService.actualizarCuenta("478758", cuentaActualizada);

            Cuenta persistida = captor.getValue();
            assertThat(persistida.getId()).isEqualTo(1L);
            assertThat(persistida.getNumeroCuenta()).isEqualTo("478758");
        }

        @Test
        @DisplayName("Debe lanzar excepción cuando la cuenta a actualizar no existe")
        void debeLanzarExcepcionCuandoCuentaNoExiste() {
            given(cuentaRepositoryPort.findByNumeroCuenta("999999")).willReturn(Optional.empty());

            Cuenta cuentaActualizada = Cuenta.builder()
                    .numeroCuenta("999999")
                    .tipoCuenta(TipoCuenta.AHORRO)
                    .saldoInicial(Dinero.de("500.00"))
                    .estado(true)
                    .clienteId("jose123")
                    .build();

            assertThatExceptionOfType(ResourceNotFoundException.class)
                    .isThrownBy(() -> cuentaService.actualizarCuenta("999999", cuentaActualizada));

            then(cuentaRepositoryPort).should(never()).save(any());
        }

        @Test
        @DisplayName("Debe forzar el numeroCuenta del path sobre el del body")
        void debeForzarNumeroCuentaDelPath() {
            Cuenta cuentaConNumeroDistinto = Cuenta.builder()
                    .numeroCuenta("diferente")
                    .tipoCuenta(TipoCuenta.AHORRO)
                    .saldoInicial(Dinero.de("1000.00"))
                    .estado(true)
                    .clienteId("jose123")
                    .build();

            ArgumentCaptor<Cuenta> captor = ArgumentCaptor.forClass(Cuenta.class);

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));
            given(cuentaRepositoryPort.save(captor.capture())).willReturn(cuentaBase);

            cuentaService.actualizarCuenta("478758", cuentaConNumeroDistinto);

            assertThat(captor.getValue().getNumeroCuenta()).isEqualTo("478758");
        }
    }

    @Nested
    @DisplayName("actualizarCuentaParcial")
    class ActualizarCuentaParcial {

        @Test
        @DisplayName("Debe actualizar solo el tipo de cuenta")
        void debeActualizarSoloTipoCuenta() {
            Cuenta patch = Cuenta.builder()
                    .tipoCuenta(TipoCuenta.CORRIENTE)
                    .build();

            ArgumentCaptor<Cuenta> captor = ArgumentCaptor.forClass(Cuenta.class);

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));
            given(cuentaRepositoryPort.save(captor.capture())).willReturn(cuentaBase);

            cuentaService.actualizarCuentaParcial("478758", patch);

            Cuenta persistida = captor.getValue();
            assertThat(persistida.getTipoCuenta()).isEqualTo(TipoCuenta.CORRIENTE);
            assertThat(persistida.getSaldoInicial().valor()).isEqualByComparingTo("2000.00");
            assertThat(persistida.getEstado()).isTrue();
        }

        @Test
        @DisplayName("Debe actualizar solo el estado")
        void debeActualizarSoloEstado() {
            Cuenta patch = Cuenta.builder()
                    .estado(false)
                    .build();

            ArgumentCaptor<Cuenta> captor = ArgumentCaptor.forClass(Cuenta.class);

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));
            given(cuentaRepositoryPort.save(captor.capture())).willReturn(cuentaBase);

            cuentaService.actualizarCuentaParcial("478758", patch);

            assertThat(captor.getValue().getEstado()).isFalse();
            assertThat(captor.getValue().getTipoCuenta()).isEqualTo(TipoCuenta.AHORRO);
        }

        @Test
        @DisplayName("Debe actualizar múltiples campos simultáneamente")
        void debeActualizarMultiplesCampos() {
            Cuenta patch = Cuenta.builder()
                    .tipoCuenta(TipoCuenta.CORRIENTE)
                    .estado(false)
                    .clienteId("mariana456")
                    .build();

            ArgumentCaptor<Cuenta> captor = ArgumentCaptor.forClass(Cuenta.class);

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));
            given(cuentaRepositoryPort.save(captor.capture())).willReturn(cuentaBase);

            cuentaService.actualizarCuentaParcial("478758", patch);

            Cuenta persistida = captor.getValue();
            assertThat(persistida.getTipoCuenta()).isEqualTo(TipoCuenta.CORRIENTE);
            assertThat(persistida.getEstado()).isFalse();
            assertThat(persistida.getClienteId()).isEqualTo("mariana456");
        }

        @Test
        @DisplayName("No debe modificar campos que son null en el patch")
        void noDebeModificarCamposNullEnElPatch() {
            Cuenta patchVacio = Cuenta.builder().build();

            ArgumentCaptor<Cuenta> captor = ArgumentCaptor.forClass(Cuenta.class);

            given(cuentaRepositoryPort.findByNumeroCuenta("478758")).willReturn(Optional.of(cuentaBase));
            given(cuentaRepositoryPort.save(captor.capture())).willReturn(cuentaBase);

            cuentaService.actualizarCuentaParcial("478758", patchVacio);

            Cuenta persistida = captor.getValue();
            assertThat(persistida.getTipoCuenta()).isEqualTo(TipoCuenta.AHORRO);
            assertThat(persistida.getEstado()).isTrue();
            assertThat(persistida.getClienteId()).isEqualTo("jose123");
            assertThat(persistida.getSaldoInicial().valor()).isEqualByComparingTo("2000.00");
        }

        @Test
        @DisplayName("Debe lanzar excepción cuando la cuenta no existe")
        void debeLanzarExcepcionCuandoCuentaNoExiste() {
            given(cuentaRepositoryPort.findByNumeroCuenta("999999")).willReturn(Optional.empty());

            Cuenta patch = Cuenta.builder().estado(false).build();

            assertThatExceptionOfType(ResourceNotFoundException.class)
                    .isThrownBy(() -> cuentaService.actualizarCuentaParcial("999999", patch));

            then(cuentaRepositoryPort).should(never()).save(any());
        }
    }

    @Nested
    @DisplayName("eliminarCuenta")
    class EliminarCuenta {

        @Test
        @DisplayName("Debe eliminar cuenta exitosamente")
        void debeEliminarCuentaExitosamente() {
            willDoNothing().given(cuentaRepositoryPort).deleteByNumeroCuenta("478758");

            assertThatNoException()
                    .isThrownBy(() -> cuentaService.eliminarCuenta("478758"));

            then(cuentaRepositoryPort).should(times(1))
                    .deleteByNumeroCuenta("478758");
        }

        @Test
        @DisplayName("Debe delegar la eliminación al repositorio sin lógica adicional")
        void debeDelegarAlRepositorio() {
            willDoNothing().given(cuentaRepositoryPort).deleteByNumeroCuenta(any());

            cuentaService.eliminarCuenta("478758");

            then(cuentaRepositoryPort).should(only()).deleteByNumeroCuenta("478758");
        }
    }
}