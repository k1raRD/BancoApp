package com.banco.bancoapp.infrastructure.adapter.out.persistence;

import com.banco.bancoapp.domain.model.Cuenta;
import com.banco.bancoapp.domain.port.out.CuentaRepositoryPort;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.entity.ClienteEntity;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.entity.CuentaEntity;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.mapper.CuentaPersistenceMapper;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.repository.ClienteJpaRepository;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.repository.CuentaJpaRepository;
import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CuentaJpaAdapter implements CuentaRepositoryPort {
    private final CuentaJpaRepository repository;
    private final ClienteJpaRepository clienteJpaRepository;
    private final CuentaPersistenceMapper mapper;

    @Override
    public Cuenta save(Cuenta cuenta) {
        if (cuenta.getId() != null) {
            CuentaEntity existing = repository.findById(cuenta.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Cuenta", "id", cuenta.getId()));

            existing.setTipoCuenta(mapper.toEntity(cuenta).getTipoCuenta());
            existing.setSaldoInicial(cuenta.getSaldoInicial().valor());
            existing.setSaldoDisponible(cuenta.getSaldoDisponible().valor());
            existing.setEstado(cuenta.getEstado());

            if (!existing.getCliente().getClienteId().equals(cuenta.getClienteId())) {
                ClienteEntity clienteEntity = clienteJpaRepository
                        .findByClienteId(cuenta.getClienteId())
                        .orElseThrow(() -> new ResourceNotFoundException("Cliente", "clienteId", cuenta.getClienteId()));
                existing.setCliente(clienteEntity);
            }

            return mapper.toDomain(repository.save(existing));
        }

        ClienteEntity clienteEntity = clienteJpaRepository
                .findByClienteId(cuenta.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente", "clienteId", cuenta.getClienteId()
                ));

        CuentaEntity entity = mapper.toEntity(cuenta);
        entity.setCliente(clienteEntity);

        return mapper.toDomain(repository.save(entity));
    }

    @Override
    public Optional<Cuenta> findByNumeroCuenta(String numeroCuenta) {
        return repository.findByNumeroCuenta(numeroCuenta).map(mapper::toDomain);
    }

    @Override
    public List<Cuenta> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public void deleteByNumeroCuenta(String numeroCuenta) {
        if (!repository.existsByNumeroCuenta(numeroCuenta)) {
            throw new ResourceNotFoundException("Cuenta", "numeroCuenta", numeroCuenta);
        }
        repository.deleteByNumeroCuenta(numeroCuenta);
    }

    @Override
    public boolean existsByNumeroCuenta(String numeroCuenta) {
        return repository.existsByNumeroCuenta(numeroCuenta);
    }

    @Override
    public List<Cuenta> findByClienteId(String clienteId) {
        return repository.findByClienteClienteId(clienteId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}