export type TipoMovimiento = 'CREDITO' | 'DEBITO';

export interface Movimiento {
  id: number;
  fecha: string;
  tipoMovimiento: TipoMovimiento;
  valor: number;
  saldo: number;
  numeroCuenta: string;
}

export interface MovimientoRequest {
  tipoMovimiento: TipoMovimiento;
  valor: number;
  numeroCuenta: string;
}
