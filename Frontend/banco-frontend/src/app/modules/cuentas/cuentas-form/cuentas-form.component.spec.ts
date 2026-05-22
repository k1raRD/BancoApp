import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { of } from 'rxjs';
import { CuentasFormComponent } from './cuentas-form.component';
import { CuentaService } from '../../../core/services/cuenta.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { Cuenta } from '../../../core/models/cuenta.model';

const mockCuenta: Cuenta = {
  numeroCuenta: '478758', tipoCuenta: 'AHORRO',
  saldoInicial: 2000, saldoDisponible: 2000,
  estado: true, clienteId: 'jose123'
};

describe('CuentasFormComponent', () => {
  let component: CuentasFormComponent;
  let fixture: ComponentFixture<CuentasFormComponent>;
  let cuentaService: jest.Mocked<CuentaService>;
  let clienteService: jest.Mocked<ClienteService>;

  beforeEach(async () => {
    const cuentaServiceMock = {
      create: jest.fn(),
      update: jest.fn()
    } as any;

    const clienteServiceMock = {
      getAll: jest.fn().mockReturnValue(of([]))
    } as any;

    await TestBed.configureTestingModule({
      declarations: [CuentasFormComponent],
      imports: [ReactiveFormsModule],
      providers: [
        { provide: CuentaService,  useValue: cuentaServiceMock },
        { provide: ClienteService, useValue: clienteServiceMock }
      ]
    }).compileComponents();

    cuentaService  = TestBed.inject(CuentaService) as jest.Mocked<CuentaService>;
    clienteService = TestBed.inject(ClienteService) as jest.Mocked<ClienteService>;
    fixture        = TestBed.createComponent(CuentasFormComponent);
    component      = fixture.componentInstance;
    fixture.detectChanges();
  });

  describe('Creación', () => {
    it('debe crear el componente', () => {
      expect(component).toBeTruthy();
    });

    it('debe ser inválido cuando está vacío', () => {
      expect(component.form.invalid).toBe(true); // ✅
    });

    it('no debe enviar si el formulario es inválido', () => {
      component.submit();
      expect(cuentaService.create).not.toHaveBeenCalled();
    });

    it('debe crear cuenta cuando el formulario es válido', () => {
      cuentaService.create.mockReturnValue(of(mockCuenta));
      const savedSpy = jest.spyOn(component.saved, 'emit');

      component.form.patchValue({
        numeroCuenta: '478758', tipoCuenta: 'AHORRO',
        saldoInicial: 2000, estado: true, clienteId: 'jose123'
      });

      component.submit();
      expect(cuentaService.create).toHaveBeenCalled();
      expect(savedSpy).toHaveBeenCalled();
    });
  });

  describe('Edición', () => {
    beforeEach(() => {
      component.cuenta = mockCuenta;
      component.ngOnChanges({
        cuenta: {
          currentValue: mockCuenta, previousValue: null,
          firstChange: true, isFirstChange: () => true
        }
      });
    });

    it('debe patchear el formulario', () => {
      expect(component.form.get('tipoCuenta')?.value).toBe('AHORRO');
    });

    it('debe deshabilitar numeroCuenta en edición', () => {
      expect(component.form.get('numeroCuenta')?.disabled).toBe(true); // ✅
    });

    it('debe deshabilitar saldoInicial en edición', () => {
      expect(component.form.get('saldoInicial')?.disabled).toBe(true); // ✅
    });

    it('debe actualizar cuenta en edición', () => {
      cuentaService.update.mockReturnValue(of(mockCuenta));
      const savedSpy = jest.spyOn(component.saved, 'emit');
      component.submit();
      expect(cuentaService.update).toHaveBeenCalledWith('478758', expect.any(Object));
      expect(savedSpy).toHaveBeenCalled();
    });
  });

  describe('Validaciones', () => {
    it('isInvalid debe retornar true cuando campo es inválido y tocado', () => {
      component.form.get('numeroCuenta')?.markAsTouched();
      expect(component.isInvalid('numeroCuenta')).toBe(true); // ✅
    });

    it('getError debe retornar mensaje para required', () => {
      component.form.get('tipoCuenta')?.markAsTouched();
      expect(component.getError('tipoCuenta')).toBe('Este campo es obligatorio');
    });

    it('debe emitir cancelled al llamar cancel()', () => {
      const cancelSpy = jest.spyOn(component.cancelled, 'emit');
      component.cancel();
      expect(cancelSpy).toHaveBeenCalled();
    });
  });
});
