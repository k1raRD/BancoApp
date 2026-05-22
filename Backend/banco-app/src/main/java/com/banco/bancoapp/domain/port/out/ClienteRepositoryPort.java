package com.banco.bancoapp.domain.port.out;

import com.banco.bancoapp.domain.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteRepositoryPort {
    Cliente save(Cliente cliente);
    Optional<Cliente> findByClienteId(String clienteId);
    List<Cliente> findAll();
    void deleteByClienteId(String clienteId);
    boolean existsByClienteId(String clienteId);
}
