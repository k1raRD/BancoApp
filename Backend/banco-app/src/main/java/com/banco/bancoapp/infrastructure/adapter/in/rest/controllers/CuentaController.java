package com.banco.bancoapp.infrastructure.adapter.in.rest.controllers;

import com.banco.bancoapp.domain.model.Cuenta;
import com.banco.bancoapp.domain.port.in.CuentaUseCase;
import com.banco.bancoapp.infrastructure.adapter.in.rest.mapper.CuentaRestMapper;
import com.banco.bancoapp.infrastructure.dto.request.CuentaRequest;
import com.banco.bancoapp.infrastructure.dto.response.ApiResponse;
import com.banco.bancoapp.infrastructure.dto.response.CuentaResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaUseCase cuentaUseCase;
    private final CuentaRestMapper mapper;

    @GetMapping
    public ApiResponse<List<CuentaResponse>> obtenerTodas() {
        log.info("GET /cuentas");
        List<CuentaResponse> response = cuentaUseCase.obtenerTodasLasCuentas()
                .stream()
                .map(mapper::toResponse)
                .toList();
        return ApiResponse.ok(response);
    }

    @GetMapping("/{numeroCuenta}")
    public ApiResponse<CuentaResponse> obtenerPorNumero(@PathVariable String numeroCuenta) {
        log.info("GET /cuentas/{}", numeroCuenta);
        return ApiResponse.ok(mapper.toResponse(
                cuentaUseCase.obtenerCuentaPorNumero(numeroCuenta)
        ));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CuentaResponse> crear(@Valid @RequestBody CuentaRequest request) {
        log.info("POST /cuentas - numeroCuenta: {}", request.getNumeroCuenta());
        Cuenta creada = cuentaUseCase.crearCuenta(mapper.toDomain(request));
        return ApiResponse.ok(mapper.toResponse(creada), "Cuenta creada exitosamente");
    }

    @PutMapping("/{numeroCuenta}")
    public ApiResponse<CuentaResponse> actualizar(
            @PathVariable String numeroCuenta,
            @Valid @RequestBody CuentaRequest request) {
        log.info("PUT /cuentas/{}", numeroCuenta);
        Cuenta actualizada = cuentaUseCase.actualizarCuenta(
                numeroCuenta, mapper.toDomain(request)
        );
        return ApiResponse.ok(mapper.toResponse(actualizada), "Cuenta actualizada exitosamente");
    }

    @PatchMapping("/{numeroCuenta}")
    public ApiResponse<CuentaResponse> actualizarParcial(
            @PathVariable String numeroCuenta,
            @RequestBody CuentaRequest request) {
        log.info("PATCH /cuentas/{}", numeroCuenta);
        Cuenta actualizada = cuentaUseCase.actualizarCuentaParcial(
                numeroCuenta, mapper.toDomain(request)
        );
        return ApiResponse.ok(mapper.toResponse(actualizada), "Cuenta actualizada parcialmente");
    }

    @DeleteMapping("/{numeroCuenta}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String numeroCuenta) {
        log.info("DELETE /cuentas/{}", numeroCuenta);
        cuentaUseCase.eliminarCuenta(numeroCuenta);
    }
}