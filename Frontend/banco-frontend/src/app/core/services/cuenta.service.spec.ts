import { TestBed } from '@angular/core/testing';
import {
  HttpClientTestingModule,
  HttpTestingController
} from '@angular/common/http/testing';
import { CuentaService } from './cuenta.service';
import { environment } from '../../../environments/environment';
import { Cuenta, CuentaRequest } from '../models/cuenta.model';

const mockCuenta: Cuenta = {
  numeroCuenta: '478758',
  tipoCuenta: 'AHORRO',
  saldoInicial: 2000,
  saldoDisponible: 2000,
  estado: true,
  clienteId: 'jose123'
};

const mockCuentaRequest: CuentaRequest = {
  numeroCuenta: '478758',
  tipoCuenta: 'AHORRO',
  saldoInicial: 2000,
  estado: true,
  clienteId: 'jose123'
};

const mockCuentas: Cuenta[] = [
  mockCuenta,
  {
    numeroCuenta: '225487',
    tipoCuenta: 'CORRIENTE',
    saldoInicial: 100,
    saldoDisponible: 700,
    estado: true,
    clienteId: 'mariana456'
  }
];

describe('CuentaService', () => {
  let service: CuentaService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiUrl}/cuentas`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [CuentaService]
    });

    service  = TestBed.inject(CuentaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    // ✅ Verifica que no queden requests sin resolver
    httpMock.verify();
  });

  // ── Creación ────────────────────────────────────────────────

  describe('Instancia', () => {
    it('debe crearse correctamente', () => {
      expect(service).toBeTruthy();
    });
  });

  // ── getAll ──────────────────────────────────────────────────

  describe('getAll()', () => {
    it('debe retornar lista de cuentas', () => {
      service.getAll().subscribe(cuentas => {
        expect(cuentas.length).toBe(2);
        expect(cuentas[0].numeroCuenta).toBe('478758');
        expect(cuentas[1].numeroCuenta).toBe('225487');
      });

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.method).toBe('GET');
      req.flush({ success: true, data: mockCuentas });
    });

    it('debe retornar lista vacía cuando no hay cuentas', () => {
      service.getAll().subscribe(cuentas => {
        expect(cuentas.length).toBe(0);
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush({ success: true, data: [] });
    });

    it('debe hacer GET a la URL correcta', () => {
      service.getAll().subscribe();

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.url).toBe(baseUrl);
      expect(req.request.body).toBeNull();
      req.flush({ success: true, data: [] });
    });
  });

  // ── getByNumero ─────────────────────────────────────────────

  describe('getByNumero()', () => {
    it('debe retornar cuenta por número', () => {
      service.getByNumero('478758').subscribe(cuenta => {
        expect(cuenta.numeroCuenta).toBe('478758');
        expect(cuenta.tipoCuenta).toBe('AHORRO');
        expect(cuenta.saldoDisponible).toBe(2000);
      });

      const req = httpMock.expectOne(`${baseUrl}/478758`);
      expect(req.request.method).toBe('GET');
      req.flush({ success: true, data: mockCuenta });
    });

    it('debe construir la URL correcta con el número de cuenta', () => {
      service.getByNumero('225487').subscribe();

      const req = httpMock.expectOne(`${baseUrl}/225487`);
      expect(req.request.url).toBe(`${baseUrl}/225487`);
      req.flush({ success: true, data: mockCuentas[1] });
    });

    it('debe propagar error cuando la cuenta no existe', () => {
      let errorRecibido: any;

      service.getByNumero('999999').subscribe({
        error: err => errorRecibido = err
      });

      const req = httpMock.expectOne(`${baseUrl}/999999`);
      req.flush(
        { success: false, message: 'Cuenta no encontrada' },
        { status: 404, statusText: 'Not Found' }
      );

      expect(errorRecibido.status).toBe(404);
    });
  });

  // ── create ──────────────────────────────────────────────────

  describe('create()', () => {
    it('debe crear una cuenta y retornarla', () => {
      service.create(mockCuentaRequest).subscribe(cuenta => {
        expect(cuenta.numeroCuenta).toBe('478758');
        expect(cuenta.tipoCuenta).toBe('AHORRO');
        expect(cuenta.saldoInicial).toBe(2000);
        expect(cuenta.clienteId).toBe('jose123');
      });

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(mockCuentaRequest);
      req.flush({ success: true, data: mockCuenta });
    });

    it('debe enviar el body correcto en el POST', () => {
      const request: CuentaRequest = {
        numeroCuenta: '495878',
        tipoCuenta: 'AHORRO',
        saldoInicial: 0,
        estado: true,
        clienteId: 'juan789'
      };

      service.create(request).subscribe();

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.body.numeroCuenta).toBe('495878');
      expect(req.request.body.tipoCuenta).toBe('AHORRO');
      expect(req.request.body.saldoInicial).toBe(0);
      expect(req.request.body.clienteId).toBe('juan789');
      req.flush({ success: true, data: { ...request, saldoDisponible: 0 } });
    });

    it('debe propagar error cuando falla la creación', () => {
      let errorRecibido: any;

      service.create(mockCuentaRequest).subscribe({
        error: err => errorRecibido = err
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush(
        { success: false, message: 'Ya existe una cuenta con ese número' },
        { status: 409, statusText: 'Conflict' }
      );

      expect(errorRecibido.status).toBe(409);
    });
  });

  // ── update ──────────────────────────────────────────────────

  describe('update()', () => {
    it('debe actualizar cuenta y retornarla', () => {
      const cuentaActualizada: Cuenta = {
        ...mockCuenta,
        estado: false
      };

      service.update('478758', mockCuentaRequest).subscribe(cuenta => {
        expect(cuenta.numeroCuenta).toBe('478758');
        expect(cuenta.estado).toBe(false);
      });

      const req = httpMock.expectOne(`${baseUrl}/478758`);
      expect(req.request.method).toBe('PUT');
      expect(req.request.body).toEqual(mockCuentaRequest);
      req.flush({ success: true, data: cuentaActualizada });
    });

    it('debe construir la URL correcta para el PUT', () => {
      service.update('225487', mockCuentaRequest).subscribe();

      const req = httpMock.expectOne(`${baseUrl}/225487`);
      expect(req.request.url).toBe(`${baseUrl}/225487`);
      expect(req.request.method).toBe('PUT');
      req.flush({ success: true, data: mockCuenta });
    });

    it('debe propagar error cuando la cuenta no existe', () => {
      let errorRecibido: any;

      service.update('999999', mockCuentaRequest).subscribe({
        error: err => errorRecibido = err
      });

      const req = httpMock.expectOne(`${baseUrl}/999999`);
      req.flush(
        { success: false, message: 'Cuenta no encontrada' },
        { status: 404, statusText: 'Not Found' }
      );

      expect(errorRecibido.status).toBe(404);
    });
  });

  // ── delete ──────────────────────────────────────────────────

  describe('delete()', () => {
    it('debe eliminar una cuenta exitosamente', () => {
      let completado = false;

      service.delete('478758').subscribe(() => {
        completado = true;
      });

      const req = httpMock.expectOne(`${baseUrl}/478758`);
      expect(req.request.method).toBe('DELETE');
      req.flush(null);

      expect(completado).toBe(true);
    });

    it('debe construir la URL correcta para el DELETE', () => {
      service.delete('225487').subscribe();

      const req = httpMock.expectOne(`${baseUrl}/225487`);
      expect(req.request.url).toBe(`${baseUrl}/225487`);
      expect(req.request.method).toBe('DELETE');
      req.flush(null);
    });

    it('debe propagar error cuando la cuenta no existe', () => {
      let errorRecibido: any;

      service.delete('999999').subscribe({
        error: err => errorRecibido = err
      });

      const req = httpMock.expectOne(`${baseUrl}/999999`);
      req.flush(
        { success: false, message: 'Cuenta no encontrada' },
        { status: 404, statusText: 'Not Found' }
      );

      expect(errorRecibido.status).toBe(404);
    });
  });
});
