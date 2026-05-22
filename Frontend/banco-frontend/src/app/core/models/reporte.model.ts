export interface EstadoCuentaResponse {
  clienteId: string;
  clienteNombre: string;
  movimientos: Reporte[];
  resumenCuentas: ResumenCuenta[];
  totalCreditos: number;
  totalDebitos: number;
  pdfBase64: string;
}

export interface ResumenCuenta {
  numeroCuenta: string;
  tipoCuenta: string;
  saldoInicial: number;
  saldoDisponible: number;
  totalCreditos: number;
  totalDebitos: number;
  estado: boolean;
}

export interface Reporte {
  fecha: string;
  cliente: string;
  numeroCuenta: string;
  tipoCuenta: string;
  saldoInicial: number;
  estado: boolean;
  movimiento: number;
  saldoDisponible: number;
}
