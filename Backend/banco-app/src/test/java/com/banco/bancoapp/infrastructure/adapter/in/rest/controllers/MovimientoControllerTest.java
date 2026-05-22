package com.banco.bancoapp.infrastructure.adapter.in.rest.controllers;

import com.banco.bancoapp.domain.exception.CupoDiarioExcedidoException;
import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import com.banco.bancoapp.domain.exception.SaldoInsuficienteException;
import com.banco.bancoapp.domain.model.Movimiento;

import com.banco.bancoapp.domain.model.enums.TipoMovimiento;
import com.banco.bancoapp.domain.model.valueObject.Dinero;
import com.banco.bancoapp.domain.port.in.MovimientoUseCase;
import com.banco.bancoapp.infrastructure.adapter.in.rest.mapper.MovimientoRestMapper;
import com.banco.bancoapp.infrastructure.dto.request.MovimientoRequest;
import com.banco.bancoapp.infrastructure.dto.response.MovimientoResponse;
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

@WebMvcTest(MovimientoController.class)
@DisplayName("MovimientoController")
class MovimientoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MovimientoUseCase movimientoUseCase;

    @MockitoBean
    private MovimientoRestMapper mapper;

    private Movimiento movimientoBase;
    private MovimientoResponse movimientoResponse;
    private MovimientoRequest movimientoRequest;

    @BeforeEach
    void setUp() {
        movimientoBase = Movimiento.builder()
                .id(1L)
                .fecha(LocalDateTime.of(2022, 10, 2, 0, 0))
                .tipoMovimiento(TipoMovimiento.CREDITO)
                .valor(Dinero.de("600.00"))
                .saldo(Dinero.de("700.00"))
                .numeroCuenta("225487")
                .build();

        movimientoResponse = MovimientoResponse.builder()
                .id(1L)
                .fecha(LocalDateTime.of(2022, 10, 2, 0, 0))
                .tipoMovimiento(TipoMovimiento.CREDITO)
                .valor(new BigDecimal("600.00"))
                .saldo(new BigDecimal("700.00"))
                .numeroCuenta("225487")
                .build();

        movimientoRequest = MovimientoRequest.builder()
                .tipoMovimiento(TipoMovimiento.CREDITO)
                .valor(new BigDecimal("600.00"))
                .numeroCuenta("225487")
                .build();
    }

    @Nested
    @DisplayName("GET /api/movimientos")
    class GetAll {

        @Test
        @DisplayName("Debe retornar lista de movimientos con status 200")
        void debeRetornarListaDeMovimientos() throws Exception {
            given(movimientoUseCase.obtenerTodosLosMovimientos())
                    .willReturn(List.of(movimientoBase));
            given(mapper.toResponse(movimientoBase)).willReturn(movimientoResponse);

            mockMvc.perform(get("/api/movimientos"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data[0].id").value(1))
                    .andExpect(jsonPath("$.data[0].numeroCuenta").value("225487"))
                    .andExpect(jsonPath("$.data[0].tipoMovimiento").value("CREDITO"));
        }
    }

    @Nested
    @DisplayName("GET /api/movimientos/{id}")
    class GetById {

        @Test
        @DisplayName("Debe retornar movimiento con status 200 cuando existe")
        void debeRetornarMovimientoCuandoExiste() throws Exception {
            given(movimientoUseCase.obtenerMovimientoPorId(1L))
                    .willReturn(movimientoBase);
            given(mapper.toResponse(movimientoBase)).willReturn(movimientoResponse);

            mockMvc.perform(get("/api/movimientos/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.valor").value(600.00));
        }

        @Test
        @DisplayName("Debe retornar 404 cuando el movimiento no existe")
        void debeRetornar404CuandoNoExiste() throws Exception {
            given(movimientoUseCase.obtenerMovimientoPorId(999L))
                    .willThrow(new ResourceNotFoundException("Movimiento", "id", 999L));

            mockMvc.perform(get("/api/movimientos/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false));
        }
    }

    @Nested
    @DisplayName("POST /api/movimientos")
    class Post {

        @Test
        @DisplayName("Debe registrar movimiento y retornar 201")
        void debeRegistrarMovimientoYRetornar201() throws Exception {
            given(mapper.toDomain(any(MovimientoRequest.class)))
                    .willReturn(movimientoBase);
            given(movimientoUseCase.registrarMovimiento(eq("225487"), any()))
                    .willReturn(movimientoBase);
            given(mapper.toResponse(movimientoBase)).willReturn(movimientoResponse);

            mockMvc.perform(post("/api/movimientos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(movimientoRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.numeroCuenta").value("225487"))
                    .andExpect(jsonPath("$.message").value("Movimiento registrado exitosamente"));
        }

        @Test
        @DisplayName("Debe retornar 400 cuando el request es inválido")
        void debeRetornar400CuandoRequestInvalido() throws Exception {
            MovimientoRequest requestInvalido = MovimientoRequest.builder().build();

            mockMvc.perform(post("/api/movimientos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestInvalido)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false));
        }

        @Test
        @DisplayName("Debe retornar 400 con mensaje 'Saldo no disponible'")
        void debeRetornar400CuandoSaldoInsuficiente() throws Exception {
            given(mapper.toDomain(any(MovimientoRequest.class)))
                    .willReturn(movimientoBase);
            given(movimientoUseCase.registrarMovimiento(any(), any()))
                    .willThrow(new SaldoInsuficienteException());

            mockMvc.perform(post("/api/movimientos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(movimientoRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Saldo no disponible"));
        }

        @Test
        @DisplayName("Debe retornar 400 con mensaje 'Cupo diario Excedido'")
        void debeRetornar400CuandoCupoDiarioExcedido() throws Exception {
            given(mapper.toDomain(any(MovimientoRequest.class)))
                    .willReturn(movimientoBase);
            given(movimientoUseCase.registrarMovimiento(any(), any()))
                    .willThrow(new CupoDiarioExcedidoException());

            mockMvc.perform(post("/api/movimientos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(movimientoRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Cupo diario Excedido"));
        }

        @Test
        @DisplayName("Debe retornar 404 cuando la cuenta no existe")
        void debeRetornar404CuandoCuentaNoExiste() throws Exception {
            given(mapper.toDomain(any(MovimientoRequest.class)))
                    .willReturn(movimientoBase);
            given(movimientoUseCase.registrarMovimiento(any(), any()))
                    .willThrow(new ResourceNotFoundException(
                            "Cuenta", "numeroCuenta", "225487"));

            mockMvc.perform(post("/api/movimientos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(movimientoRequest)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false));
        }
    }

    @Nested
    @DisplayName("DELETE /api/movimientos/{id}")
    class Delete {

        @Test
        @DisplayName("Debe eliminar movimiento y retornar 204")
        void debeEliminarMovimientoYRetornar204() throws Exception {
            willDoNothing().given(movimientoUseCase).eliminarMovimiento(1L);

            mockMvc.perform(delete("/api/movimientos/1"))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Debe retornar 404 cuando el movimiento a eliminar no existe")
        void debeRetornar404CuandoNoExiste() throws Exception {
            willThrow(new ResourceNotFoundException("Movimiento", "id", 999L))
                    .given(movimientoUseCase).eliminarMovimiento(999L);

            mockMvc.perform(delete("/api/movimientos/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false));
        }
    }
}