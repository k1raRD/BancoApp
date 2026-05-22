package com.banco.bancoapp.infrastructure.adapter.out.persistence;

import com.banco.bancoapp.domain.model.Movimiento;
import com.banco.bancoapp.domain.port.out.MovimientoRepositoryPort;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.entity.CuentaEntity;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.entity.MovimientoEntity;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.mapper.MovimientoPersistenceMapper;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.repository.CuentaJpaRepository;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.repository.MovimientoJpaRepository;
import com.banco.bancoapp.domain.exception.ResourceNotFoundException;
import com.banco.bancoapp.domain.model.valueObject.Dinero;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MovimientoJpaAdapter implements MovimientoRepositoryPort {
    private final MovimientoJpaRepository repository;
    private final CuentaJpaRepository cuentaJpaRepository;
    private final MovimientoPersistenceMapper mapper;

    @Override
    public Movimiento save(Movimiento movimiento) {
        CuentaEntity cuentaEntity = cuentaJpaRepository
                .findByNumeroCuenta(movimiento.getNumeroCuenta())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta", "numeroCuenta", movimiento.getNumeroCuenta()));

        MovimientoEntity entity = mapper.toEntity(movimiento);
        entity.setCuenta(cuentaEntity);
        return mapper.toDomain(repository.save(entity));
    }

    @Override
    public Optional<Movimiento> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Movimiento> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Movimiento", "id", id);
        }
        repository.deleteById(id);
    }

    @Override
    public List<Movimiento> findByCuentaAndFechaRange(
            String numeroCuenta, LocalDateTime inicio, LocalDateTime fin) {
        return repository.findByCuentaAndFechaRange(numeroCuenta, inicio, fin)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Movimiento> findByClienteAndFechaRange(
            String clienteId, LocalDateTime inicio, LocalDateTime fin) {
        return repository.findByClienteAndFechaRange(clienteId, inicio, fin)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public Dinero sumDebitosDiarios(String numeroCuenta, LocalDateTime inicioDia) {
        return Dinero.de(repository.sumDebitosDiarios(numeroCuenta, inicioDia));
    }
}