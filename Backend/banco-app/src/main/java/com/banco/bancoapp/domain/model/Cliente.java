package com.banco.bancoapp.domain.model;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Cliente extends Persona{
    private String clienteId;
    private String contrasena;
    private Boolean estado;
}
