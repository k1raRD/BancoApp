package com.banco.bancoapp.application.service;

import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import com.banco.bancoapp.domain.model.Cliente;
import com.banco.bancoapp.domain.port.in.ClienteUseCase;
import com.banco.bancoapp.domain.port.out.ClienteRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteService implements ClienteUseCase {

    private final ClienteRepositoryPort repositoryPort;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public Cliente crearCliente(Cliente cliente) {
        if (repositoryPort.existsByClienteId(cliente.getClienteId())) {
            throw new IllegalArgumentException("Ya existe un cliente con clienteId: " + cliente.getClienteId());
        }

        cliente.setContrasena(passwordEncoder.encode(cliente.getContrasena()));
        return repositoryPort.save(cliente);
    }

    @Override
    public Cliente obtenerClientePorId(String clienteId) {
        return repositoryPort.findByClienteId(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "clienteId", clienteId));
    }

    @Override
    public List<Cliente> obtenerTodosLosClientes() {
        return repositoryPort.findAll();
    }

    @Override
    @Transactional
    public Cliente actualizarCliente(String clienteId, Cliente clienteActualizado) {
        Cliente existente = obtenerClientePorId(clienteId);
        clienteActualizado.setId(existente.getId());
        clienteActualizado.setClienteId(clienteId);
        clienteActualizado.setContrasena(passwordEncoder.encode(clienteActualizado.getContrasena()));
        return repositoryPort.save(clienteActualizado);
    }

    @Override
    @Transactional
    public Cliente actualizarClienteParcial(String clienteId, Cliente clienteParcial) {
        Cliente existente = obtenerClientePorId(clienteId);

        if (clienteParcial.getNombre() != null) existente.setNombre(clienteParcial.getNombre());
        if (clienteParcial.getGenero() != null) existente.setGenero(clienteParcial.getGenero());
        if (clienteParcial.getEdad() != null) existente.setEdad(clienteParcial.getEdad());
        if (clienteParcial.getDireccion() != null) existente.setDireccion(clienteParcial.getDireccion());
        if (clienteParcial.getTelefono() != null) existente.setTelefono(clienteParcial.getTelefono());
        if (clienteParcial.getEstado() != null) existente.setEstado(clienteParcial.getEstado());
        if (clienteParcial.getContrasena() != null) {
            existente.setContrasena(passwordEncoder.encode(clienteParcial.getContrasena()));
        }

        return repositoryPort.save(existente);
    }

    @Override
    @Transactional
    public void eliminarCliente(String clienteId) {
        repositoryPort.deleteByClienteId(clienteId);
    }
}