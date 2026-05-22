package com.banco.bancoapp.infrastructure.adapter.in.rest.mapper;

import com.banco.bancoapp.domain.model.Movimiento;
import com.banco.bancoapp.domain.model.valueObject.Dinero;
import com.banco.bancoapp.infrastructure.dto.request.MovimientoRequest;
import com.banco.bancoapp.infrastructure.dto.response.MovimientoResponse;
import org.mapstruct.*;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface MovimientoRestMapper {

    @Mapping(target = "valor", source = "valor", qualifiedByName = "bigDecimalToDinero")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fecha", ignore = true)
    @Mapping(target = "saldo", ignore = true)
    Movimiento toDomain(MovimientoRequest request);

    @Mapping(target = "valor", source = "valor", qualifiedByName = "dineroToBigDecimal")
    @Mapping(target = "saldo", source = "saldo", qualifiedByName = "dineroToBigDecimal")
    MovimientoResponse toResponse(Movimiento movimiento);

    @Named("bigDecimalToDinero")
    default Dinero bigDecimalToDinero(BigDecimal value) {
        return value != null ? Dinero.de(value) : null;
    }

    @Named("dineroToBigDecimal")
    default BigDecimal dineroToBigDecimal(Dinero dinero) {
        return dinero != null ? dinero.valor() : null;
    }
}