import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { of } from 'rxjs';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { MovimientosListComponent } from './movimientos-list.component';
import { MovimientoService } from '../../../core/services/movimiento.service';
import { NotificationService } from '../../../shared/components/notification/notification.service';
import { Movimiento } from '../../../core/models/movimiento.model';

const mockMovimientos: Movimiento[] = [
  { id: 1, fecha: '2022-10-02T00:00:00', tipoMovimiento: 'CREDITO', valor: 600, saldo: 700, numeroCuenta: '225487' },
  { id: 2, fecha: '2022-08-02T00:00:00', tipoMovimiento: 'DEBITO',  valor: -540, saldo: 0, numeroCuenta: '496825' }
];

describe('MovimientosListComponent', () => {
  let component: MovimientosListComponent;
  let fixture: ComponentFixture<MovimientosListComponent>;
  let movimientoService: jest.Mocked<MovimientoService>;
  let notificationService: jest.Mocked<NotificationService>;

  beforeEach(async () => {
    const movimientoServiceMock = {
      getAll:  jest.fn().mockReturnValue(of(mockMovimientos)),
      delete:  jest.fn(),
      create:  jest.fn()
    } as any;

    const notificationServiceMock = {
      success: jest.fn(),
      error:   jest.fn()
    } as any;

    await TestBed.configureTestingModule({
      declarations: [MovimientosListComponent],
      imports: [ReactiveFormsModule],
      providers: [
        { provide: MovimientoService,   useValue: movimientoServiceMock },
        { provide: NotificationService, useValue: notificationServiceMock }
      ],
      schemas: [NO_ERRORS_SCHEMA]
    }).compileComponents();

    movimientoService   = TestBed.inject(MovimientoService) as jest.Mocked<MovimientoService>;
    notificationService = TestBed.inject(NotificationService) as jest.Mocked<NotificationService>;
    fixture             = TestBed.createComponent(MovimientosListComponent);
    component           = fixture.componentInstance;
    fixture.detectChanges();
  });

  describe('Inicialización', () => {
    it('debe crear el componente', () => {
      expect(component).toBeTruthy();
    });

    it('debe cargar movimientos al iniciar', () => {
      expect(movimientoService.getAll).toHaveBeenCalledTimes(1);
      expect(component.movimientos.length).toBe(2);
    });

    it('debe setear loading en false', () => {
      expect(component.loading).toBe(false); // ✅
    });
  });

  describe('Búsqueda', () => {
    it('debe filtrar por número de cuenta', fakeAsync(() => {
      component.searchControl.setValue('225487');
      tick(300);
      expect(component.filteredMovimientos.length).toBe(1);
    }));

    it('debe filtrar por tipo', fakeAsync(() => {
      component.searchControl.setValue('debito');
      tick(300);
      expect(component.filteredMovimientos.length).toBe(1);
    }));

    it('debe mostrar todos cuando término vacío', fakeAsync(() => {
      component.searchControl.setValue('debito');
      tick(300);
      component.searchControl.setValue('');
      tick(300);
      expect(component.filteredMovimientos.length).toBe(2);
    }));
  });

  describe('isDebito', () => {
    it('debe retornar true para DEBITO', () => {
      expect(component.isDebito(mockMovimientos[1])).toBe(true); // ✅
    });

    it('debe retornar false para CREDITO', () => {
      expect(component.isDebito(mockMovimientos[0])).toBe(false); // ✅
    });
  });

  describe('Modal', () => {
    it('debe abrir modal', () => {
      component.openCreate();
      expect(component.showForm).toBe(true); // ✅
    });

    it('debe cerrar modal', () => {
      component.openCreate();
      component.closeForm();
      expect(component.showForm).toBe(false); // ✅
    });

    it('debe recargar al guardar', () => {
      component.openCreate();
      component.onSaved();
      expect(component.showForm).toBe(false); // ✅
      expect(movimientoService.getAll).toHaveBeenCalledTimes(2);
    });
  });

  describe('Eliminar', () => {
    it('debe abrir dialog de confirmación', () => {
      component.delete(mockMovimientos[0]);
      expect(component.showDialog).toBe(true);
    });

    it('debe eliminar al confirmar', () => {
      movimientoService.delete.mockReturnValue(of(void 0));
      component.delete(mockMovimientos[0]);
      component.onDialogConfirmed();
      expect(movimientoService.delete).toHaveBeenCalledWith(1);
      expect(notificationService.success).toHaveBeenCalledWith('Movimiento eliminado');
    });

    it('no debe eliminar al cancelar', () => {
      component.delete(mockMovimientos[0]);
      component.onDialogCancelled();
      expect(movimientoService.delete).not.toHaveBeenCalled();
    });
  });
});
