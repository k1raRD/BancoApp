import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { of } from 'rxjs';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { CuentasListComponent } from './cuentas-list.component';
import { CuentaService } from '../../../core/services/cuenta.service';
import { NotificationService } from '../../../shared/components/notification/notification.service';
import { Cuenta } from '../../../core/models/cuenta.model';

const mockCuentas: Cuenta[] = [
  {
    numeroCuenta: '478758', tipoCuenta: 'AHORRO',
    saldoInicial: 2000, saldoDisponible: 2000,
    estado: true, clienteId: 'jose123'
  },
  {
    numeroCuenta: '225487', tipoCuenta: 'CORRIENTE',
    saldoInicial: 100, saldoDisponible: 100,
    estado: true, clienteId: 'mariana456'
  }
];

describe('CuentasListComponent', () => {
  let component: CuentasListComponent;
  let fixture: ComponentFixture<CuentasListComponent>;
  let cuentaService: jest.Mocked<CuentaService>;
  let notificationService: jest.Mocked<NotificationService>;

  beforeEach(async () => {
    const cuentaServiceMock = {
      getAll:  jest.fn().mockReturnValue(of(mockCuentas)),
      delete:  jest.fn(),
      create:  jest.fn(),
      update:  jest.fn(),
      getByNumero: jest.fn()
    } as any;

    const notificationServiceMock = {
      success: jest.fn(),
      error:   jest.fn(),
      remove:  jest.fn()
    } as any;

    await TestBed.configureTestingModule({
      declarations: [CuentasListComponent],
      imports: [ReactiveFormsModule],
      providers: [
        { provide: CuentaService,       useValue: cuentaServiceMock },
        { provide: NotificationService, useValue: notificationServiceMock }
      ],
      schemas: [NO_ERRORS_SCHEMA]
    }).compileComponents();

    cuentaService       = TestBed.inject(CuentaService) as jest.Mocked<CuentaService>;
    notificationService = TestBed.inject(NotificationService) as jest.Mocked<NotificationService>;
    fixture             = TestBed.createComponent(CuentasListComponent);
    component           = fixture.componentInstance;
    fixture.detectChanges();
  });

  describe('Inicialización', () => {
    it('debe crear el componente', () => {
      expect(component).toBeTruthy();
    });

    it('debe cargar cuentas al iniciar', () => {
      expect(cuentaService.getAll).toHaveBeenCalledTimes(1);
      expect(component.cuentas.length).toBe(2);
    });

    it('debe setear loading en false tras cargar', () => {
      expect(component.loading).toBe(false); // ✅ toBe(false) en lugar de toBeFalse()
    });
  });

  describe('Búsqueda', () => {
    it('debe filtrar por número de cuenta', fakeAsync(() => {
      component.searchControl.setValue('478758');
      tick(300);
      expect(component.filteredCuentas.length).toBe(1);
    }));

    it('debe filtrar por tipo', fakeAsync(() => {
      component.searchControl.setValue('corriente');
      tick(300);
      expect(component.filteredCuentas.length).toBe(1);
      expect(component.filteredCuentas[0].tipoCuenta).toBe('CORRIENTE');
    }));

    it('debe mostrar todas cuando el término está vacío', fakeAsync(() => {
      component.searchControl.setValue('478758');
      tick(300);
      component.searchControl.setValue('');
      tick(300);
      expect(component.filteredCuentas.length).toBe(2);
    }));
  });

  describe('Modal', () => {
    it('debe abrir modal de creación', () => {
      component.openCreate();
      expect(component.showForm).toBe(true); // ✅
      expect(component.selectedCuenta).toBeNull();
    });

    it('debe abrir modal de edición', () => {
      component.openEdit(mockCuentas[0]);
      expect(component.showForm).toBe(true); // ✅
      expect(component.selectedCuenta?.numeroCuenta).toBe('478758');
    });

    it('debe cerrar modal', () => {
      component.openCreate();
      component.closeForm();
      expect(component.showForm).toBe(false); // ✅
    });
  });

  describe('Eliminar', () => {
    it('debe abrir dialog de confirmación', () => {
      component.delete(mockCuentas[0]);
      expect(component.showDialog).toBe(true);
    });

    it('debe eliminar cuenta al confirmar', () => {
      cuentaService.delete.mockReturnValue(of(void 0));
      component.delete(mockCuentas[0]);
      component.onDialogConfirmed();
      expect(cuentaService.delete).toHaveBeenCalledWith('478758');
      expect(notificationService.success).toHaveBeenCalledWith('Cuenta eliminada');
    });

    it('no debe eliminar al cancelar', () => {
      component.delete(mockCuentas[0]);
      component.onDialogCancelled();
      expect(cuentaService.delete).not.toHaveBeenCalled();
      expect(component.showDialog).toBe(false);
    });
  });
});
