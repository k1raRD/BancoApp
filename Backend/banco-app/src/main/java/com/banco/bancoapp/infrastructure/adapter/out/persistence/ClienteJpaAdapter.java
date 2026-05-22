package com.banco.bancoapp.infrastructure.adapter.out.persistence;

import com.banco.bancoapp.domain.model.Cliente;
import com.banco.bancoapp.domain.port.out.ClienteRepositoryPort;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.mapper.ClientePersistenceMapper;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.repository.ClienteJpaRepository;
import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ClienteJpaAdapter implements ClienteRepositoryPort {

    private final ClienteJpaRepository repository;
    private final ClientePersistenceMapper mapper;

    @Override
    public Cliente save(Cliente cliente) {
        return mapper.toDomain(repository.save(mapper.toEntity(cliente)));
    }

    @Override
    public Optional<Cliente> findByClienteId(String clienteId) {
        return repository.findByClienteId(clienteId).map(mapper::toDomain);
    }

    @Override
    public List<Cliente> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public void deleteByClienteId(String clienteId) {
        if (!repository.existsByClienteId(clienteId)) {
            throw new ResourceNotFoundException("Cliente", "clienteId", clienteId);
        }
        repository.deleteByClienteId(clienteId);
    }

    @Override
    public boolean existsByClienteId(String clienteId) {
        return repository.existsByClienteId(clienteId);
    }
}