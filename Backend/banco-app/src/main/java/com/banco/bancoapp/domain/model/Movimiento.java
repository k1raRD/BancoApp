package com.banco.bancoapp.domain.model;

import com.banco.bancoapp.domain.model.enums.TipoMovimiento;
import com.banco.bancoapp.domain.model.valueObject.Dinero;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Movimiento {
    private Long id;
    private LocalDateTime fecha;
    private TipoMovimiento tipoMovimiento;
    private Dinero valor;
    private Dinero saldo;
    private String numeroCuenta;
    private Long cuentaId;
}
