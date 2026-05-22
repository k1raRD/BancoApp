package com.banco.bancoapp.infrastructure.dto.request;

import com.banco.bancoapp.domain.model.enums.TipoMovimiento;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoRequest {

    @NotNull(message = "El tipo de movimiento es obligatorio")
    private TipoMovimiento tipoMovimiento;

    @NotNull(message = "El valor es obligatorio")
    @DecimalMin(value = "0.01", message = "El valor debe ser mayor a cero")
    private BigDecimal valor;

    @NotBlank(message = "El número de cuenta es obligatorio")
    private String numeroCuenta;
}
