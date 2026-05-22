package com.banco.bancoapp.infrastructure.adapter.in.rest.controllers;

import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import com.banco.bancoapp.domain.model.Cliente;
import com.banco.bancoapp.domain.port.in.ClienteUseCase;
import com.banco.bancoapp.infrastructure.adapter.in.rest.mapper.ClienteRestMapper;
import com.banco.bancoapp.infrastructure.dto.request.ClienteRequest;
import com.banco.bancoapp.infrastructure.dto.response.ClienteResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClienteController.class)
@DisplayName("ClienteController")
class ClienteControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ClienteUseCase clienteUseCase;

    @MockitoBean
    private ClienteRestMapper mapper;

    private Cliente clienteBase;
    private ClienteResponse clienteResponse;
    private ClienteRequest clienteRequest;

    @BeforeEach
    void setUp() {
        clienteBase = Cliente.builder()
                .clienteId("jose123")
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(30)
                .identificacion("1001")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .estado(true)
                .build();

        clienteResponse = ClienteResponse.builder()
                .clienteId("jose123")
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(30)
                .identificacion("1001")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .estado(true)
                .build();

        clienteRequest = ClienteRequest.builder()
                .clienteId("jose123")
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(30)
                .identificacion("1001")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .contrasena("1234")
                .estado(true)
                .build();
    }

    @Nested
    @DisplayName("GET /api/clientes")
    class GetAll {

        @Test
        @DisplayName("Debe retornar lista de clientes con status 200")
        void debeRetornarListaDeClientes() throws Exception {
            given(clienteUseCase.obtenerTodosLosClientes())
                    .willReturn(List.of(clienteBase));
            given(mapper.toResponse(clienteBase)).willReturn(clienteResponse);

            mockMvc.perform(get("/api/clientes"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data[0].clienteId").value("jose123"))
                    .andExpect(jsonPath("$.data[0].nombre").value("Jose Lema"))
                    .andExpect(jsonPath("$.data[0].estado").value(true));
        }

        @Test
        @DisplayName("Debe retornar lista vacía cuando no hay clientes")
        void debeRetornarListaVacia() throws Exception {
            given(clienteUseCase.obtenerTodosLosClientes()).willReturn(List.of());

            mockMvc.perform(get("/api/clientes"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data").isEmpty());
        }
    }

    @Nested
    @DisplayName("GET /api/clientes/{clienteId}")
    class GetById {

        @Test
        @DisplayName("Debe retornar cliente con status 200 cuando existe")
        void debeRetornarClienteCuandoExiste() throws Exception {
            given(clienteUseCase.obtenerClientePorId("jose123"))
                    .willReturn(clienteBase);
            given(mapper.toResponse(clienteBase)).willReturn(clienteResponse);

            mockMvc.perform(get("/api/clientes/jose123"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.clienteId").value("jose123"))
                    .andExpect(jsonPath("$.data.nombre").value("Jose Lema"));
        }

        @Test
        @DisplayName("Debe retornar 404 cuando el cliente no existe")
        void debeRetornar404CuandoNoExiste() throws Exception {
            given(clienteUseCase.obtenerClientePorId("noexiste"))
                    .willThrow(new ResourceNotFoundException(
                            "Cliente", "clienteId", "noexiste"));

            mockMvc.perform(get("/api/clientes/noexiste"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").isNotEmpty());
        }
    }

    @Nested
    @DisplayName("POST /api/clientes")
    class Post {

        @Test
        @DisplayName("Debe crear cliente y retornar 201")
        void debeCrearClienteYRetornar201() throws Exception {
            given(mapper.toDomain(any(ClienteRequest.class))).willReturn(clienteBase);
            given(clienteUseCase.crearCliente(clienteBase)).willReturn(clienteBase);
            given(mapper.toResponse(clienteBase)).willReturn(clienteResponse);

            mockMvc.perform(post("/api/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(clienteRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.clienteId").value("jose123"))
                    .andExpect(jsonPath("$.message").value("Cliente creado exitosamente"));
        }

        @Test
        @DisplayName("Debe retornar 400 cuando el request tiene campos inválidos")
        void debeRetornar400CuandoRequestInvalido() throws Exception {
            ClienteRequest requestInvalido = ClienteRequest.builder().build();

            mockMvc.perform(post("/api/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestInvalido)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false));
        }

        @Test
        @DisplayName("Debe retornar 409 cuando el clienteId ya existe")
        void debeRetornar409CuandoClienteIdDuplicado() throws Exception {
            given(mapper.toDomain(any(ClienteRequest.class))).willReturn(clienteBase);
            given(clienteUseCase.crearCliente(any()))
                    .willThrow(new IllegalArgumentException(
                            "Ya existe un cliente con clienteId: jose123"));

            mockMvc.perform(post("/api/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(clienteRequest)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").isNotEmpty());
        }
    }

    @Nested
    @DisplayName("PUT /api/clientes/{clienteId}")
    class Put {

        @Test
        @DisplayName("Debe actualizar cliente y retornar 200")
        void debeActualizarClienteYRetornar200() throws Exception {
            given(mapper.toDomain(any(ClienteRequest.class))).willReturn(clienteBase);
            given(clienteUseCase.actualizarCliente(eq("jose123"), any()))
                    .willReturn(clienteBase);
            given(mapper.toResponse(clienteBase)).willReturn(clienteResponse);

            mockMvc.perform(put("/api/clientes/jose123")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(clienteRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Cliente actualizado exitosamente"));
        }

        @Test
        @DisplayName("Debe retornar 404 cuando el cliente a actualizar no existe")
        void debeRetornar404CuandoNoExiste() throws Exception {
            given(mapper.toDomain(any(ClienteRequest.class))).willReturn(clienteBase);
            given(clienteUseCase.actualizarCliente(eq("noexiste"), any()))
                    .willThrow(new ResourceNotFoundException(
                            "Cliente", "clienteId", "noexiste"));

            mockMvc.perform(put("/api/clientes/noexiste")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(clienteRequest)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false));
        }
    }

    @Nested
    @DisplayName("PATCH /api/clientes/{clienteId}")
    class Patch {

        @Test
        @DisplayName("Debe actualizar parcialmente el cliente y retornar 200")
        void debeActualizarParcialmenteYRetornar200() throws Exception {
            ClienteRequest patchRequest = ClienteRequest.builder()
                    .estado(false)
                    .build();

            given(mapper.toDomain(any(ClienteRequest.class))).willReturn(clienteBase);
            given(clienteUseCase.actualizarClienteParcial(eq("jose123"), any()))
                    .willReturn(clienteBase);
            given(mapper.toResponse(clienteBase)).willReturn(clienteResponse);

            mockMvc.perform(patch("/api/clientes/jose123")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(patchRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Cliente actualizado parcialmente"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/clientes/{clienteId}")
    class Delete {

        @Test
        @DisplayName("Debe eliminar cliente y retornar 204")
        void debeEliminarClienteYRetornar204() throws Exception {
            willDoNothing().given(clienteUseCase).eliminarCliente("jose123");

            mockMvc.perform(delete("/api/clientes/jose123"))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Debe retornar 404 cuando el cliente a eliminar no existe")
        void debeRetornar404CuandoNoExiste() throws Exception {
            willThrow(new ResourceNotFoundException("Cliente", "clienteId", "noexiste"))
                    .given(clienteUseCase).eliminarCliente("noexiste");

            mockMvc.perform(delete("/api/clientes/noexiste"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false));
        }
    }
}