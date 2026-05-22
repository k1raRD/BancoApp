package com.banco.bancoapp.infrastructure.adapter.in.rest.mapper;

import com.banco.bancoapp.domain.model.Cliente;
import com.banco.bancoapp.infrastructure.dto.request.ClienteRequest;
import com.banco.bancoapp.infrastructure.dto.response.ClienteResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ClienteRestMapper {

    @Mapping(target = "id", ignore = true)
    Cliente toDomain(ClienteRequest request);

    ClienteResponse toResponse(Cliente cliente);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateDomainFromRequest(ClienteRequest request, @MappingTarget Cliente cliente);
}