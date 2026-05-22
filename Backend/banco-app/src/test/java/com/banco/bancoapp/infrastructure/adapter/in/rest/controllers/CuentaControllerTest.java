package com.banco.bancoapp.infrastructure.adapter.in.rest.controllers;

import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import com.banco.bancoapp.domain.model.Cuenta;
import com.banco.bancoapp.domain.model.enums.TipoCuenta;
import com.banco.bancoapp.domain.model.valueObject.Dinero;
import com.banco.bancoapp.domain.port.in.CuentaUseCase;
import com.banco.bancoapp.infrastructure.adapter.in.rest.mapper.CuentaRestMapper;
import com.banco.bancoapp.infrastructure.dto.request.CuentaRequest;
import com.banco.bancoapp.infrastructure.dto.response.CuentaResponse;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CuentaController.class)
@DisplayName("CuentaController")
class CuentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CuentaUseCase cuentaUseCase;

    @MockitoBean
    private CuentaRestMapper mapper;

    private Cuenta cuentaBase;
    private CuentaResponse cuentaResponse;
    private CuentaRequest cuentaRequest;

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

        cuentaResponse = CuentaResponse.builder()
                .numeroCuenta("478758")
                .tipoCuenta(TipoCuenta.AHORRO)
                .saldoInicial(new BigDecimal("2000.00"))
                .saldoDisponible(new BigDecimal("2000.00"))
                .estado(true)
                .clienteId("jose123")
                .build();

        cuentaRequest = CuentaRequest.builder()
                .numeroCuenta("478758")
                .tipoCuenta(TipoCuenta.AHORRO)
                .saldoInicial(new BigDecimal("2000.00"))
                .estado(true)
                .clienteId("jose123")
                .build();
    }

    @Nested
    @DisplayName("GET /api/cuentas")
    class GetAll {

        @Test
        @DisplayName("Debe retornar lista de cuentas con status 200")
        void debeRetornarListaDeCuentas() throws Exception {
            given(cuentaUseCase.obtenerTodasLasCuentas())
                    .willReturn(List.of(cuentaBase));
            given(mapper.toResponse(cuentaBase)).willReturn(cuentaResponse);

            mockMvc.perform(get("/api/cuentas"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data[0].numeroCuenta").value("478758"))
                    .andExpect(jsonPath("$.data[0].tipoCuenta").value("AHORRO"))
                    .andExpect(jsonPath("$.data[0].saldoDisponible").value(2000.00));
        }

        @Test
        @DisplayName("Debe retornar lista vacía cuando no hay cuentas")
        void debeRetornarListaVacia() throws Exception {
            given(cuentaUseCase.obtenerTodasLasCuentas()).willReturn(List.of());

            mockMvc.perform(get("/api/cuentas"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").isEmpty());
        }
    }

    @Nested
    @DisplayName("GET /api/cuentas/{numeroCuenta}")
    class GetByNumero {

        @Test
        @DisplayName("Debe retornar cuenta con status 200 cuando existe")
        void debeRetornarCuentaCuandoExiste() throws Exception {
            given(cuentaUseCase.obtenerCuentaPorNumero("478758"))
                    .willReturn(cuentaBase);
            given(mapper.toResponse(cuentaBase)).willReturn(cuentaResponse);

            mockMvc.perform(get("/api/cuentas/478758"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.numeroCuenta").value("478758"))
                    .andExpect(jsonPath("$.data.estado").value(true));
        }

        @Test
        @DisplayName("Debe retornar 404 cuando la cuenta no existe")
        void debeRetornar404CuandoNoExiste() throws Exception {
            given(cuentaUseCase.obtenerCuentaPorNumero("999999"))
                    .willThrow(new ResourceNotFoundException(
                            "Cuenta", "numeroCuenta", "999999"));

            mockMvc.perform(get("/api/cuentas/999999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false));
        }
    }

    @Nested
    @DisplayName("POST /api/cuentas")
    class Post {

        @Test
        @DisplayName("Debe crear cuenta y retornar 201")
        void debeCrearCuentaYRetornar201() throws Exception {
            given(mapper.toDomain(any(CuentaRequest.class))).willReturn(cuentaBase);
            given(cuentaUseCase.crearCuenta(cuentaBase)).willReturn(cuentaBase);
            given(mapper.toResponse(cuentaBase)).willReturn(cuentaResponse);

            mockMvc.perform(post("/api/cuentas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(cuentaRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.numeroCuenta").value("478758"))
                    .andExpect(jsonPath("$.message").value("Cuenta creada exitosamente"));
        }

        @Test
        @DisplayName("Debe retornar 400 cuando el request es inválido")
        void debeRetornar400CuandoRequestInvalido() throws Exception {
            CuentaRequest requestInvalido = CuentaRequest.builder().build();

            mockMvc.perform(post("/api/cuentas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestInvalido)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false));
        }

        @Test
        @DisplayName("Debe retornar 404 cuando el cliente no existe")
        void debeRetornar404CuandoClienteNoExiste() throws Exception {
            given(mapper.toDomain(any(CuentaRequest.class))).willReturn(cuentaBase);
            given(cuentaUseCase.crearCuenta(any()))
                    .willThrow(new ResourceNotFoundException(
                            "Cliente", "clienteId", "jose123"));

            mockMvc.perform(post("/api/cuentas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(cuentaRequest)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false));
        }

        @Test
        @DisplayName("Debe retornar 409 cuando el número de cuenta ya existe")
        void debeRetornar409CuandoNumeroCuentaDuplicado() throws Exception {
            given(mapper.toDomain(any(CuentaRequest.class))).willReturn(cuentaBase);
            given(cuentaUseCase.crearCuenta(any()))
                    .willThrow(new IllegalArgumentException(
                            "Ya existe una cuenta con número: 478758"));

            mockMvc.perform(post("/api/cuentas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(cuentaRequest)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.success").value(false));
        }
    }

    @Nested
    @DisplayName("PUT /api/cuentas/{numeroCuenta}")
    class Put {

        @Test
        @DisplayName("Debe actualizar cuenta y retornar 200")
        void debeActualizarCuentaYRetornar200() throws Exception {
            given(mapper.toDomain(any(CuentaRequest.class))).willReturn(cuentaBase);
            given(cuentaUseCase.actualizarCuenta(eq("478758"), any()))
                    .willReturn(cuentaBase);
            given(mapper.toResponse(cuentaBase)).willReturn(cuentaResponse);

            mockMvc.perform(put("/api/cuentas/478758")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(cuentaRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Cuenta actualizada exitosamente"));
        }

        @Test
        @DisplayName("Debe retornar 404 cuando la cuenta a actualizar no existe")
        void debeRetornar404CuandoNoExiste() throws Exception {
            given(mapper.toDomain(any(CuentaRequest.class))).willReturn(cuentaBase);
            given(cuentaUseCase.actualizarCuenta(eq("999999"), any()))
                    .willThrow(new ResourceNotFoundException(
                            "Cuenta", "numeroCuenta", "999999"));

            mockMvc.perform(put("/api/cuentas/999999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(cuentaRequest)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false));
        }
    }

    @Nested
    @DisplayName("PATCH /api/cuentas/{numeroCuenta}")
    class PatchCuenta {

        @Test
        @DisplayName("Debe actualizar parcialmente cuenta y retornar 200")
        void debeActualizarParcialmenteYRetornar200() throws Exception {
            CuentaRequest patchRequest = CuentaRequest.builder()
                    .estado(false)
                    .build();

            given(mapper.toDomain(any(CuentaRequest.class))).willReturn(cuentaBase);
            given(cuentaUseCase.actualizarCuentaParcial(eq("478758"), any()))
                    .willReturn(cuentaBase);
            given(mapper.toResponse(cuentaBase)).willReturn(cuentaResponse);

            mockMvc.perform(patch("/api/cuentas/478758")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(patchRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Cuenta actualizada parcialmente"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/cuentas/{numeroCuenta}")
    class DeleteCuenta {

        @Test
        @DisplayName("Debe eliminar cuenta y retornar 204")
        void debeEliminarCuentaYRetornar204() throws Exception {
            willDoNothing().given(cuentaUseCase).eliminarCuenta("478758");

            mockMvc.perform(delete("/api/cuentas/478758"))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Debe retornar 404 cuando la cuenta a eliminar no existe")
        void debeRetornar404CuandoNoExiste() throws Exception {
            willThrow(new ResourceNotFoundException(
                    "Cuenta", "numeroCuenta", "999999"))
                    .given(cuentaUseCase).eliminarCuenta("999999");

            mockMvc.perform(delete("/api/cuentas/999999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false));
        }
    }
}