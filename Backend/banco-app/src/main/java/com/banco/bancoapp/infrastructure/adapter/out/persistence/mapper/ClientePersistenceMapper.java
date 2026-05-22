package com.banco.bancoapp.infrastructure.adapter.out.persistence.mapper;

import com.banco.bancoapp.domain.model.Cliente;
import com.banco.bancoapp.infrastructure.adapter.out.persistence.entity.ClienteEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ClientePersistenceMapper {

    @Mapping(target = "cuentas", ignore = true)
    @Mapping(target = "creadoEn", ignore = true)
    @Mapping(target = "actualizadoEn", ignore = true)
    ClienteEntity toEntity(Cliente cliente);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "clienteId", source = "clienteId")
    @Mapping(target = "nombre", source = "nombre")
    @Mapping(target = "genero", source = "genero")
    @Mapping(target = "edad", source = "edad")
    @Mapping(target = "identificacion", source = "identificacion")
    @Mapping(target = "direccion", source = "direccion")
    @Mapping(target = "telefono", source = "telefono")
    @Mapping(target = "contrasena", source = "contrasena")
    @Mapping(target = "estado", source = "estado")
    Cliente toDomain(ClienteEntity entity);
}