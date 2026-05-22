package com.banco.bancoapp.infrastructure.adapter.in.rest.controllers;

import com.banco.bancoapp.domain.model.Movimiento;
import com.banco.bancoapp.domain.port.in.MovimientoUseCase;
import com.banco.bancoapp.infrastructure.adapter.in.rest.mapper.MovimientoRestMapper;
import com.banco.bancoapp.infrastructure.dto.request.MovimientoRequest;
import com.banco.bancoapp.infrastructure.dto.response.ApiResponse;
import com.banco.bancoapp.infrastructure.dto.response.MovimientoResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

    private final MovimientoUseCase movimientoUseCase;
    private final MovimientoRestMapper mapper;

    @GetMapping
    public ApiResponse<List<MovimientoResponse>> obtenerTodos() {
        log.info("GET /movimientos");
        List<MovimientoResponse> response = movimientoUseCase.obtenerTodosLosMovimientos()
                .stream()
                .map(mapper::toResponse)
                .toList();
        return ApiResponse.ok(response);
    }

    @GetMapping("/{id}")
    public ApiResponse<MovimientoResponse> obtenerPorId(@PathVariable Long id) {
        log.info("GET /movimientos/{}", id);
        return ApiResponse.ok(mapper.toResponse(
                movimientoUseCase.obtenerMovimientoPorId(id)
        ));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MovimientoResponse> registrar(
            @Valid @RequestBody MovimientoRequest request) {
        log.info("POST /movimientos - cuenta: {}", request.getNumeroCuenta());
        Movimiento creado = movimientoUseCase.registrarMovimiento(
                request.getNumeroCuenta(),
                mapper.toDomain(request)
        );
        return ApiResponse.ok(mapper.toResponse(creado), "Movimiento registrado exitosamente");
    }

    @PutMapping("/{id}")
    public ApiResponse<MovimientoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody MovimientoRequest request) {
        log.info("PUT /movimientos/{}", id);
        Movimiento actualizado = movimientoUseCase.actualizarMovimiento(
                id, mapper.toDomain(request)
        );
        return ApiResponse.ok(mapper.toResponse(actualizado), "Movimiento actualizado exitosamente");
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        log.info("DELETE /movimientos/{}", id);
        movimientoUseCase.eliminarMovimiento(id);
    }
}