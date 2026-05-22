import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { of } from 'rxjs';
import { MovimientosFormComponent } from './movimientos-form.component';
import { MovimientoService } from '../../../core/services/movimiento.service';
import { CuentaService } from '../../../core/services/cuenta.service';
import { Movimiento } from '../../../core/models/movimiento.model';
import { Cuenta } from '../../../core/models/cuenta.model';

const mockMovimiento: Movimiento = {
  id: 1, fecha: '2022-10-02T00:00:00',
  tipoMovimiento: 'CREDITO', valor: 600,
  saldo: 700, numeroCuenta: '225487'
};

const mockCuentas: Cuenta[] = [{
  numeroCuenta: '225487', tipoCuenta: 'CORRIENTE',
  saldoInicial: 100, saldoDisponible: 700,
  estado: true, clienteId: 'mariana456'
}];

describe('MovimientosFormComponent', () => {
  let component: MovimientosFormComponent;
  let fixture: ComponentFixture<MovimientosFormComponent>;
  let movimientoService: jest.Mocked<MovimientoService>;
  let cuentaService: jest.Mocked<CuentaService>;

  beforeEach(async () => {
    const movimientoServiceMock = { create: jest.fn() } as any;
    const cuentaServiceMock     = { getAll: jest.fn().mockReturnValue(of(mockCuentas)) } as any;

    await TestBed.configureTestingModule({
      declarations: [MovimientosFormComponent],
      imports: [ReactiveFormsModule],
      providers: [
        { provide: MovimientoService, useValue: movimientoServiceMock },
        { provide: CuentaService,     useValue: cuentaServiceMock }
      ]
    }).compileComponents();

    movimientoService = TestBed.inject(MovimientoService) as jest.Mocked<MovimientoService>;
    cuentaService     = TestBed.inject(CuentaService) as jest.Mocked<CuentaService>;
    fixture           = TestBed.createComponent(MovimientosFormComponent);
    component         = fixture.componentInstance;
    fixture.detectChanges();
  });

  describe('Inicialización', () => {
    it('debe crear el componente', () => {
      expect(component).toBeTruthy();
    });

    it('debe cargar cuentas activas', () => {
      expect(cuentaService.getAll).toHaveBeenCalledTimes(1);
      expect(component.cuentas.length).toBe(1);
    });

    it('debe ser inválido cuando está vacío', () => {
      expect(component.form.invalid).toBe(true); // ✅
    });
  });

  describe('Selección de cuenta', () => {
    it('debe mostrar saldo al seleccionar cuenta', () => {
      component.form.get('numeroCuenta')?.setValue('225487');
      expect(component.cuentaSeleccionada?.saldoDisponible).toBe(700);
    });

    it('debe limpiar cuenta si no hay match', () => {
      component.form.get('numeroCuenta')?.setValue('999999');
      expect(component.cuentaSeleccionada).toBeNull();
    });
  });

  describe('Submit', () => {
    it('no debe enviar si el formulario es inválido', () => {
      component.submit();
      expect(movimientoService.create).not.toHaveBeenCalled();
    });

    it('debe marcar campos como touched al submit inválido', () => {
      component.submit();
      expect(component.form.get('numeroCuenta')?.touched).toBe(true); // ✅
      expect(component.form.get('tipoMovimiento')?.touched).toBe(true); // ✅
    });

    it('debe registrar movimiento válido', () => {
      movimientoService.create.mockReturnValue(of(mockMovimiento));
      const savedSpy = jest.spyOn(component.saved, 'emit');

      component.form.patchValue({
        numeroCuenta: '225487',
        tipoMovimiento: 'CREDITO',
        valor: 600
      });

      component.submit();
      expect(movimientoService.create).toHaveBeenCalled();
      expect(savedSpy).toHaveBeenCalled();
    });
  });

  describe('Validaciones', () => {
    it('isInvalid debe retornar true', () => {
      component.form.get('valor')?.markAsTouched();
      expect(component.isInvalid('valor')).toBe(true); // ✅
    });

    it('debe emitir cancelled', () => {
      const cancelSpy = jest.spyOn(component.cancelled, 'emit');
      component.cancel();
      expect(cancelSpy).toHaveBeenCalled();
    });
  });
});
