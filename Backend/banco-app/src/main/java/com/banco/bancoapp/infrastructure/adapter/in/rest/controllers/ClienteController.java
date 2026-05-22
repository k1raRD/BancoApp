package com.banco.bancoapp.infrastructure.adapter.in.rest.controllers;

import com.banco.bancoapp.domain.model.Cliente;
import com.banco.bancoapp.domain.port.in.ClienteUseCase;
import com.banco.bancoapp.infrastructure.adapter.in.rest.mapper.ClienteRestMapper;
import com.banco.bancoapp.infrastructure.dto.request.ClienteRequest;
import com.banco.bancoapp.infrastructure.dto.response.ApiResponse;
import com.banco.bancoapp.infrastructure.dto.response.ClienteResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {
    private final ClienteUseCase clienteUseCase;
    private final ClienteRestMapper mapper;

    @GetMapping
    public ApiResponse<List<ClienteResponse>> obtenerTodos() {
        log.info("GET /clientes");
        List<ClienteResponse> response = clienteUseCase.obtenerTodosLosClientes()
                .stream()
                .map(mapper::toResponse)
                .toList();
        return ApiResponse.ok(response);
    }

    @GetMapping("/{clienteId}")
    public ApiResponse<ClienteResponse> obtenerPorId(@PathVariable String clienteId) {
        log.info("GET /clientes/{}", clienteId);
        return ApiResponse.ok(mapper.toResponse(clienteUseCase.obtenerClientePorId(clienteId)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ClienteResponse> crear(@Valid @RequestBody ClienteRequest request) {
        log.info("POST /clientes - clienteId: {}", request.getClienteId());
        Cliente creado = clienteUseCase.crearCliente(mapper.toDomain(request));
        return ApiResponse.ok(mapper.toResponse(creado), "Cliente creado exitosamente");
    }

    @PutMapping("/{clienteId}")
    public ApiResponse<ClienteResponse> actualizar(@PathVariable String clienteId,
                                                   @Valid @RequestBody ClienteRequest request) {
        log.info("PUT /clientes/{}", clienteId);
        Cliente actualizado = clienteUseCase.actualizarCliente(clienteId, mapper.toDomain(request));
        return ApiResponse.ok(mapper.toResponse(actualizado), "Cliente actualizado exitosamente");
    }

    @PatchMapping("/{clienteId}")
    public ApiResponse<ClienteResponse> actualizarParcial(@PathVariable String clienteId,
                                                          @RequestBody ClienteRequest request) {
        log.info("PATCH /clientes/{}", clienteId);
        Cliente actualizado = clienteUseCase.actualizarClienteParcial(clienteId, mapper.toDomain(request));
        return ApiResponse.ok(mapper.toResponse(actualizado), "Cliente actualizado parcialmente");
    }

    @DeleteMapping("/{clienteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String clienteId) {
        log.info("DELETE /clientes/{}", clienteId);
        clienteUseCase.eliminarCliente(clienteId);
    }
}