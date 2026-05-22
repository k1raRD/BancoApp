package com.banco.bancoapp.infrastructure.adapter.in.rest.mapper;

import com.banco.bancoapp.domain.model.Cuenta;
import com.banco.bancoapp.domain.model.valueObject.Dinero;
import com.banco.bancoapp.infrastructure.dto.request.CuentaRequest;
import com.banco.bancoapp.infrastructure.dto.response.CuentaResponse;
import org.mapstruct.*;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface CuentaRestMapper {

    @Mapping(target = "saldoInicial", source = "saldoInicial", qualifiedByName = "bigDecimalToDinero")
    @Mapping(target = "saldoDisponible", source = "saldoInicial", qualifiedByName = "bigDecimalToDinero")
    @Mapping(target = "id", ignore = true)
    Cuenta toDomain(CuentaRequest request);

    @Mapping(target = "saldoInicial", source = "saldoInicial", qualifiedByName = "dineroToBigDecimal")
    @Mapping(target = "saldoDisponible", source = "saldoDisponible", qualifiedByName = "dineroToBigDecimal")
    CuentaResponse toResponse(Cuenta cuenta);

    @Named("bigDecimalToDinero")
    default Dinero bigDecimalToDinero(BigDecimal value) {
        return value != null ? Dinero.de(value) : null;
    }

    @Named("dineroToBigDecimal")
    default BigDecimal dineroToBigDecimal(Dinero dinero) {
        return dinero != null ? dinero.valor() : null;
    }
}