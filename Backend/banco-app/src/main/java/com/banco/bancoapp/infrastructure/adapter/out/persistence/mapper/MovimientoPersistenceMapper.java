package com.banco.bancoapp.infrastructure.adapter.out.persistence.mapper;

import com.banco.bancoapp.domain.model.Movimiento;
import com.banco.bancoapp.domain.model.valueObject.Dinero;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.entity.MovimientoEntity;
import org.mapstruct.*;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface MovimientoPersistenceMapper {

    @Mapping(target = "cuenta", ignore = true)
    @Mapping(target = "valor", source = "valor", qualifiedByName = "dineroToBigDecimal")
    @Mapping(target = "saldo", source = "saldo", qualifiedByName = "dineroToBigDecimal")
    MovimientoEntity toEntity(Movimiento movimiento);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fecha", source = "fecha")
    @Mapping(target = "tipoMovimiento", source = "tipoMovimiento")
    @Mapping(target = "valor", source = "valor", qualifiedByName = "bigDecimalToDinero")
    @Mapping(target = "saldo", source = "saldo", qualifiedByName = "bigDecimalToDinero")
    @Mapping(target = "numeroCuenta", source = "cuenta.numeroCuenta")
    @Mapping(target = "cuentaId", source = "cuenta.id")
    Movimiento toDomain(MovimientoEntity entity);

    @Named("dineroToBigDecimal")
    default BigDecimal dineroToBigDecimal(Dinero dinero) {
        return dinero != null ? dinero.valor() : null;
    }

    @Named("bigDecimalToDinero")
    default Dinero bigDecimalToDinero(BigDecimal value) {
        return value != null ? Dinero.de(value) : null;
    }
}