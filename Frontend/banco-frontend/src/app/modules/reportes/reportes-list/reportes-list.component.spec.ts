import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { of } from 'rxjs';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ReportesListComponent } from './reportes-list.component';
import { ReporteService } from '../../../core/services/reporte.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { NotificationService } from '../../../shared/components/notification/notification.service';
import { EstadoCuentaResponse } from '../../../core/models/reporte.model';
import { Cliente } from '../../../core/models/cliente.model';

const mockEstadoCuenta: EstadoCuentaResponse = {
  clienteId: 'mariana456',
  clienteNombre: 'Marianela Montalvo',
  movimientos: [
    {
      fecha: '2022-10-02T00:00:00', cliente: 'Marianela Montalvo',
      numeroCuenta: '225487', tipoCuenta: 'CORRIENTE',
      saldoInicial: 100, estado: true, movimiento: 600, saldoDisponible: 700
    },
    {
      fecha: '2022-08-02T00:00:00', cliente: 'Marianela Montalvo',
      numeroCuenta: '496825', tipoCuenta: 'AHORRO',
      saldoInicial: 540, estado: true, movimiento: -540, saldoDisponible: 0
    }
  ],
  resumenCuentas: [],
  totalCreditos: 600,
  totalDebitos: 540,
  pdfBase64: 'base64string'
};

const mockClientes: Cliente[] = [{
  clienteId: 'mariana456', nombre: 'Marianela Montalvo',
  genero: 'Femenino', edad: 28,
  identificacion: '1002', direccion: 'Amazonas',
  telefono: '097548965', estado: true
}];

describe('ReportesListComponent', () => {
  let component: ReportesListComponent;
  let fixture: ComponentFixture<ReportesListComponent>;
  let reporteService: jest.Mocked<ReporteService>;
  let clienteService: jest.Mocked<ClienteService>;
  let notificationService: jest.Mocked<NotificationService>;

  beforeEach(async () => {
    const reporteServiceMock = {
      generarReporte: jest.fn()
    } as any;

    const clienteServiceMock = {
      getAll: jest.fn().mockReturnValue(of(mockClientes))
    } as any;

    const notificationServiceMock = {
      success: jest.fn(),
      error:   jest.fn()
    } as any;

    await TestBed.configureTestingModule({
      declarations: [ReportesListComponent],
      imports: [ReactiveFormsModule],
      providers: [
        { provide: ReporteService,      useValue: reporteServiceMock },
        { provide: ClienteService,      useValue: clienteServiceMock },
        { provide: NotificationService, useValue: notificationServiceMock }
      ],
      schemas: [NO_ERRORS_SCHEMA]
    }).compileComponents();

    reporteService      = TestBed.inject(ReporteService) as jest.Mocked<ReporteService>;
    clienteService      = TestBed.inject(ClienteService) as jest.Mocked<ClienteService>;
    notificationService = TestBed.inject(NotificationService) as jest.Mocked<NotificationService>;
    fixture             = TestBed.createComponent(ReportesListComponent);
    component           = fixture.componentInstance;
    fixture.detectChanges();
  });

  describe('Inicialización', () => {
    it('debe crear el componente', () => {
      expect(component).toBeTruthy();
    });

    it('debe cargar clientes al iniciar', () => {
      expect(clienteService.getAll).toHaveBeenCalledTimes(1);
      expect(component.clientes.length).toBe(1);
    });

    it('debe inicializar el formulario con fechas', () => {
      expect(component.form.get('fechaInicio')?.value).toBeTruthy();
      expect(component.form.get('fechaFin')?.value).toBeTruthy();
    });
  });

  describe('Búsqueda', () => {
    it('no debe buscar si el formulario es inválido', () => {
      component.buscar();
      expect(reporteService.generarReporte).not.toHaveBeenCalled();
    });

    it('debe buscar con parámetros correctos', () => {
      reporteService.generarReporte.mockReturnValue(of(mockEstadoCuenta));

      component.form.patchValue({
        clienteId: 'mariana456',
        fechaInicio: '2022-01-01',
        fechaFin: '2022-12-31'
      });

      component.buscar();

      expect(reporteService.generarReporte)
        .toHaveBeenCalledWith('mariana456', '2022-01-01', '2022-12-31');
      expect(component.estadoCuenta).toEqual(mockEstadoCuenta);
    });

    it('debe mostrar error cuando no hay resultados', () => {
      reporteService.generarReporte.mockReturnValue(of({
        ...mockEstadoCuenta,
        movimientos: []
      }));

      component.form.patchValue({
        clienteId: 'mariana456',
        fechaInicio: '2022-01-01',
        fechaFin: '2022-12-31'
      });

      component.buscar();
      expect(notificationService.error).toHaveBeenCalled();
    });
  });

  describe('Getters calculados', () => {
    beforeEach(() => {
      component.estadoCuenta = mockEstadoCuenta; // ✅ usa estadoCuenta
    });

    it('totalCreditos debe ser 600', () => {
      expect(component.totalCreditos).toBe(600);
    });

    it('totalDebitos debe ser 540', () => {
      expect(component.totalDebitos).toBe(540);
    });

    it('saldoFinal debe ser el último saldo', () => {
      expect(component.saldoFinal).toBe(0);
    });

    it('debe retornar 0 si no hay estadoCuenta', () => {
      component.estadoCuenta = null;
      expect(component.totalCreditos).toBe(0);
      expect(component.totalDebitos).toBe(0);
      expect(component.saldoFinal).toBe(0);
    });
  });

  describe('Validación rango de fechas', () => {
    it('debe marcar error rangoInvalido cuando inicio > fin', () => {
      component.form.patchValue({
        clienteId: 'mariana456',
        fechaInicio: '2022-12-31',
        fechaFin: '2022-01-01'
      });
      expect(component.form.errors?.['rangoInvalido']).toBe(true); // ✅
    });

    it('no debe marcar error cuando rango es válido', () => {
      component.form.patchValue({
        clienteId: 'mariana456',
        fechaInicio: '2022-01-01',
        fechaFin: '2022-12-31'
      });
      expect(component.form.errors).toBeNull();
    });
  });
});
