package com.banco.bancoapp.application.service;

import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import com.banco.bancoapp.domain.model.Cliente;
import com.banco.bancoapp.domain.port.out.ClienteRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClienteService")
class ClienteServiceTest {
    @Mock
    private ClienteRepositoryPort repositoryPort;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private ClienteService clienteService;

    private Cliente clienteBase;

    @BeforeEach
    void setUp() {
        clienteBase = Cliente.builder()
                .id(1L)
                .clienteId("jose123")
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(30)
                .identificacion("1234567890")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .contrasena("1234")
                .estado(true)
                .build();
    }

    @Nested
    @DisplayName("crearCliente")
    class CrearCliente {

        @Test
        @DisplayName("Debe crear cliente exitosamente cuando no existe")
        void debeCrearClienteExitosamente() {
            given(repositoryPort.existsByClienteId("jose123")).willReturn(false);
            given(passwordEncoder.encode("1234")).willReturn("hashed_1234");
            given(repositoryPort.save(any(Cliente.class))).willReturn(clienteBase);

            Cliente resultado = clienteService.crearCliente(clienteBase);

            assertThat(resultado).isNotNull();
            assertThat(resultado.getClienteId()).isEqualTo("jose123");
            assertThat(resultado.getNombre()).isEqualTo("Jose Lema");

            then(repositoryPort).should(times(1)).save(any(Cliente.class));
            then(passwordEncoder).should(times(1)).encode("1234");
        }

        @Test
        @DisplayName("Debe lanzar excepción cuando clienteId ya existe")
        void debeLanzarExcepcionSiClienteIdExiste() {
            given(repositoryPort.existsByClienteId("jose123")).willReturn(true);

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> clienteService.crearCliente(clienteBase))
                    .withMessageContaining("jose123");

            then(repositoryPort).should(never()).save(any());
        }
    }

    @Nested
    @DisplayName("obtenerClientePorId")
    class ObtenerClientePorId {

        @Test
        @DisplayName("Debe retornar cliente cuando existe")
        void debeRetornarClienteCuandoExiste() {
            given(repositoryPort.findByClienteId("jose123"))
                    .willReturn(Optional.of(clienteBase));

            Cliente resultado = clienteService.obtenerClientePorId("jose123");

            assertThat(resultado.getClienteId()).isEqualTo("jose123");
            assertThat(resultado.getNombre()).isEqualTo("Jose Lema");
        }

        @Test
        @DisplayName("Debe lanzar ResourceNotFoundException cuando no existe")
        void debeLanzarExcepcionCuandoNoExiste() {
            given(repositoryPort.findByClienteId("noexiste"))
                    .willReturn(Optional.empty());

            assertThatExceptionOfType(ResourceNotFoundException.class)
                    .isThrownBy(() -> clienteService.obtenerClientePorId("noexiste"))
                    .withMessageContaining("noexiste");
        }
    }

    @Nested
    @DisplayName("obtenerTodosLosClientes")
    class ObtenerTodos {

        @Test
        @DisplayName("Debe retornar lista de clientes")
        void debeRetornarListaDeClientes() {
            given(repositoryPort.findAll()).willReturn(List.of(clienteBase));

            List<Cliente> resultado = clienteService.obtenerTodosLosClientes();

            assertThat(resultado).hasSize(1);
            assertThat(resultado.get(0).getNombre()).isEqualTo("Jose Lema");
        }

        @Test
        @DisplayName("Debe retornar lista vacía cuando no hay clientes")
        void debeRetornarListaVacia() {
            given(repositoryPort.findAll()).willReturn(List.of());

            assertThat(clienteService.obtenerTodosLosClientes()).isEmpty();
        }
    }

    @Nested
    @DisplayName("eliminarCliente")
    class EliminarCliente {

        @Test
        @DisplayName("Debe eliminar cliente exitosamente")
        void debeEliminarClienteExitosamente() {
            willDoNothing().given(repositoryPort).deleteByClienteId("jose123");

            assertThatNoException()
                    .isThrownBy(() -> clienteService.eliminarCliente("jose123"));

            then(repositoryPort).should(times(1)).deleteByClienteId("jose123");
        }
    }
}