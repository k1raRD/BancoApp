package com.banco.bancoapp.infrastructure.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadoCuentaResponse {
    private String clienteId;
    private String clienteNombre;

    private List<ReporteResponse> movimientos;

    private List<ResumenCuenta> resumenCuentas;

    private BigDecimal totalCreditos;
    private BigDecimal totalDebitos;

    private String pdfBase64;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResumenCuenta {
        private String numeroCuenta;
        private String tipoCuenta;
        private BigDecimal saldoInicial;
        private BigDecimal saldoDisponible;
        private BigDecimal totalCreditos;
        private BigDecimal totalDebitos;
        private Boolean estado;
    }
}
