package com.banco.bancoapp.domain.port.in;

import com.banco.bancoapp.domain.model.Cliente;

import java.util.List;

public interface ClienteUseCase {
    Cliente crearCliente(Cliente cliente);
    Cliente obtenerClientePorId(String clienteId);
    List<Cliente> obtenerTodosLosClientes();
    Cliente actualizarCliente(String clienteId, Cliente cliente);
    Cliente actualizarClienteParcial(String clienteId, Cliente cliente);
    void eliminarCliente(String clienteId);
}
