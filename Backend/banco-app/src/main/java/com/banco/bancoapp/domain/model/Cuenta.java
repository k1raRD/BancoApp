package com.banco.bancoapp.domain.model;

import com.banco.bancoapp.domain.model.enums.TipoCuenta;
import com.banco.bancoapp.domain.model.valueObject.Dinero;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cuenta {
    private Long id;
    private String numeroCuenta;
    private TipoCuenta tipoCuenta;
    private Dinero saldoInicial;
    private Dinero saldoDisponible;
    private Boolean estado;
    private String clienteId;
}
