package com.banco.bancoapp.infrastructure.adapter.out.persistence.repository;

import com.banco.bancoapp.infrastructure.adapter.out.persistence.entity.MovimientoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoJpaRepository extends JpaRepository<MovimientoEntity, Long> {

    @Query("""
            SELECT m FROM MovimientoEntity m
            WHERE m.cuenta.numeroCuenta = :numeroCuenta
            AND m.fecha BETWEEN :inicio AND :fin
            """)
    List<MovimientoEntity> findByCuentaAndFechaRange(
            @Param("numeroCuenta") String numeroCuenta,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
            SELECT m FROM MovimientoEntity m
            WHERE m.cuenta.cliente.clienteId = :clienteId
            AND m.fecha BETWEEN :inicio AND :fin
            """)
    List<MovimientoEntity> findByClienteAndFechaRange(
            @Param("clienteId") String clienteId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
            SELECT COALESCE(SUM(ABS(m.valor)), 0)
            FROM MovimientoEntity m
            WHERE m.cuenta.numeroCuenta = :numeroCuenta
            AND m.tipoMovimiento = 'DEBITO'
            AND m.fecha >= :inicioDia
            """)
    java.math.BigDecimal sumDebitosDiarios(
            @Param("numeroCuenta") String numeroCuenta,
            @Param("inicioDia") LocalDateTime inicioDia
    );
}