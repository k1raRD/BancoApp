package com.banco.bancoapp.infrastructure.adapter.out.persistence.mapper;

import com.banco.bancoapp.domain.model.Cuenta;
import com.banco.bancoapp.domain.model.enums.TipoCuenta;
import com.banco.bancoapp.domain.model.valueObject.Dinero;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.entity.CuentaEntity;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.entity.enums.TipoCuentaEntity;
import org.mapstruct.*;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface CuentaPersistenceMapper {

    @Mapping(target = "cliente", ignore = true)
    @Mapping(target = "movimientos", ignore = true)
    @Mapping(target = "saldoInicial", source = "saldoInicial", qualifiedByName = "dineroToBigDecimal")
    @Mapping(target = "saldoDisponible", source = "saldoDisponible", qualifiedByName = "dineroToBigDecimal")
    @Mapping(target = "tipoCuenta", source = "tipoCuenta", qualifiedByName = "tipoCuentaToEntity")
    CuentaEntity toEntity(Cuenta cuenta);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "numeroCuenta", source = "numeroCuenta")
    @Mapping(target = "tipoCuenta", source = "tipoCuenta", qualifiedByName = "tipoCuentaToDomain")
    @Mapping(target = "saldoInicial", source = "saldoInicial", qualifiedByName = "bigDecimalToDinero")
    @Mapping(target = "saldoDisponible", source = "saldoDisponible", qualifiedByName = "bigDecimalToDinero")
    @Mapping(target = "estado", source = "estado")
    @Mapping(target = "clienteId", source = "cliente.clienteId")
    Cuenta toDomain(CuentaEntity entity);

    @Named("dineroToBigDecimal")
    default BigDecimal dineroToBigDecimal(Dinero dinero) {
        return dinero != null ? dinero.valor() : null;
    }

    @Named("bigDecimalToDinero")
    default Dinero bigDecimalToDinero(BigDecimal value) {
        return value != null ? Dinero.de(value) : null;
    }

    @Named("tipoCuentaToEntity")
    default TipoCuentaEntity tipoCuentaToEntity(TipoCuenta tipo) {
        return tipo != null ? TipoCuentaEntity.valueOf(tipo.name()) : null;
    }

    @Named("tipoCuentaToDomain")
    default TipoCuenta tipoCuentaToDomain(TipoCuentaEntity tipo) {
        return tipo != null ? TipoCuenta.valueOf(tipo.name()) : null;
    }
}