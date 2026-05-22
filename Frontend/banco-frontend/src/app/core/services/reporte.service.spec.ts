import { TestBed } from '@angular/core/testing';
import {
  HttpClientTestingModule,
  HttpTestingController
} from '@angular/common/http/testing';
import { ReporteService } from './reporte.service';
import { environment } from '../../../environments/environment';
import { EstadoCuentaResponse } from '../models/reporte.model';

const mockEstadoCuenta: EstadoCuentaResponse = {
  clienteId:      'mariana456',
  clienteNombre:  'Marianela Montalvo',
  movimientos: [
    {
      fecha:            '2022-10-02T00:00:00',
      cliente:          'Marianela Montalvo',
      numeroCuenta:     '225487',
      tipoCuenta:       'CORRIENTE',
      saldoInicial:     100,
      estado:           true,
      movimiento:       600,
      saldoDisponible:  700
    },
    {
      fecha:            '2022-08-02T00:00:00',
      cliente:          'Marianela Montalvo',
      numeroCuenta:     '496825',
      tipoCuenta:       'AHORRO',
      saldoInicial:     540,
      estado:           true,
      movimiento:       -540,
      saldoDisponible:  0
    }
  ],
  resumenCuentas: [
    {
      numeroCuenta:    '225487',
      tipoCuenta:      'CORRIENTE',
      saldoInicial:    100,
      saldoDisponible: 700,
      totalCreditos:   600,
      totalDebitos:    0,
      estado:          true
    }
  ],
  totalCreditos: 600,
  totalDebitos:  540,
  pdfBase64:     'JVBERi0xLjMKbase64encodedpdf=='
};

const mockEstadoCuentaVacio: EstadoCuentaResponse = {
  clienteId:      'jose123',
  clienteNombre:  'Jose Lema',
  movimientos:    [],
  resumenCuentas: [],
  totalCreditos:  0,
  totalDebitos:   0,
  pdfBase64:      ''
};

// ── Suite principal ──────────────────────────────────────────

describe('ReporteService', () => {
  let service: ReporteService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiUrl}/reportes`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ReporteService]
    });

    service  = TestBed.inject(ReporteService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  // ── Instancia ──────────────────────────────────────────────

  describe('Instancia', () => {
    it('debe crearse correctamente', () => {
      expect(service).toBeTruthy();
    });
  });

  // ── generarReporte ─────────────────────────────────────────

  describe('generarReporte()', () => {

    it('debe retornar el estado de cuenta completo', () => {
      service.generarReporte('mariana456', '2022-01-01', '2022-12-31')
        .subscribe(resultado => {
          expect(resultado.clienteId).toBe('mariana456');
          expect(resultado.clienteNombre).toBe('Marianela Montalvo');
          expect(resultado.movimientos.length).toBe(2);
          expect(resultado.resumenCuentas.length).toBe(1);
          expect(resultado.totalCreditos).toBe(600);
          expect(resultado.totalDebitos).toBe(540);
          expect(resultado.pdfBase64).toBeTruthy();
        });

      const req = httpMock.expectOne(r =>
        r.url === baseUrl && r.method === 'GET'
      );
      req.flush({ success: true, data: mockEstadoCuenta });
    });

    it('debe hacer GET a la URL correcta', () => {
      service.generarReporte('mariana456', '2022-01-01', '2022-12-31')
        .subscribe();

      const req = httpMock.expectOne(r =>
        r.url === baseUrl && r.method === 'GET'
      );
      expect(req.request.method).toBe('GET');
      expect(req.request.url).toBe(baseUrl);
      req.flush({ success: true, data: mockEstadoCuenta });
    });

    it('debe enviar el parámetro fecha con formato correcto', () => {
      service.generarReporte('mariana456', '2022-01-01', '2022-12-31')
        .subscribe();

      const req = httpMock.expectOne(r =>
        r.url === baseUrl && r.method === 'GET'
      );

      // ✅ Verifica que fecha se forma como "inicio,fin"
      expect(req.request.params.get('fecha')).toBe('2022-01-01,2022-12-31');
      req.flush({ success: true, data: mockEstadoCuenta });
    });

    it('debe enviar el parámetro cliente correctamente', () => {
      service.generarReporte('mariana456', '2022-01-01', '2022-12-31')
        .subscribe();

      const req = httpMock.expectOne(r =>
        r.url === baseUrl && r.method === 'GET'
      );

      expect(req.request.params.get('cliente')).toBe('mariana456');
      req.flush({ success: true, data: mockEstadoCuenta });
    });

    it('debe enviar ambos parámetros correctamente', () => {
      service.generarReporte('jose123', '2023-01-01', '2023-06-30')
        .subscribe();

      const req = httpMock.expectOne(r =>
        r.url === baseUrl && r.method === 'GET'
      );

      expect(req.request.params.get('fecha')).toBe('2023-01-01,2023-06-30');
      expect(req.request.params.get('cliente')).toBe('jose123');
      req.flush({ success: true, data: mockEstadoCuentaVacio });
    });

    it('debe retornar estado de cuenta sin movimientos', () => {
      service.generarReporte('jose123', '2023-01-01', '2023-06-30')
        .subscribe(resultado => {
          expect(resultado.movimientos.length).toBe(0);
          expect(resultado.resumenCuentas.length).toBe(0);
          expect(resultado.totalCreditos).toBe(0);
          expect(resultado.totalDebitos).toBe(0);
        });

      const req = httpMock.expectOne(r =>
        r.url === baseUrl && r.method === 'GET'
      );
      req.flush({ success: true, data: mockEstadoCuentaVacio });
    });

    it('debe mapear correctamente los movimientos del response', () => {
      service.generarReporte('mariana456', '2022-01-01', '2022-12-31')
        .subscribe(resultado => {
          const primer = resultado.movimientos[0];
          expect(primer.numeroCuenta).toBe('225487');
          expect(primer.tipoCuenta).toBe('CORRIENTE');
          expect(primer.movimiento).toBe(600);
          expect(primer.saldoDisponible).toBe(700);
          expect(primer.estado).toBe(true);

          const segundo = resultado.movimientos[1];
          expect(segundo.movimiento).toBe(-540);
          expect(segundo.saldoDisponible).toBe(0);
        });

      const req = httpMock.expectOne(r =>
        r.url === baseUrl && r.method === 'GET'
      );
      req.flush({ success: true, data: mockEstadoCuenta });
    });

    it('debe mapear correctamente el resumen por cuenta', () => {
      service.generarReporte('mariana456', '2022-01-01', '2022-12-31')
        .subscribe(resultado => {
          const resumen = resultado.resumenCuentas[0];
          expect(resumen.numeroCuenta).toBe('225487');
          expect(resumen.totalCreditos).toBe(600);
          expect(resumen.totalDebitos).toBe(0);
          expect(resumen.saldoDisponible).toBe(700);
        });

      const req = httpMock.expectOne(r =>
        r.url === baseUrl && r.method === 'GET'
      );
      req.flush({ success: true, data: mockEstadoCuenta });
    });

    it('debe incluir pdfBase64 en el response', () => {
      service.generarReporte('mariana456', '2022-01-01', '2022-12-31')
        .subscribe(resultado => {
          expect(resultado.pdfBase64).toBe('JVBERi0xLjMKbase64encodedpdf==');
        });

      const req = httpMock.expectOne(r =>
        r.url === baseUrl && r.method === 'GET'
      );
      req.flush({ success: true, data: mockEstadoCuenta });
    });

    it('debe no enviar body en el GET', () => {
      service.generarReporte('mariana456', '2022-01-01', '2022-12-31')
        .subscribe();

      const req = httpMock.expectOne(r =>
        r.url === baseUrl && r.method === 'GET'
      );
      expect(req.request.body).toBeNull();
      req.flush({ success: true, data: mockEstadoCuenta });
    });

    it('debe propagar error 404 cuando el cliente no existe', () => {
      let errorRecibido: any;

      service.generarReporte('noexiste', '2022-01-01', '2022-12-31')
        .subscribe({
          error: err => errorRecibido = err
        });

      const req = httpMock.expectOne(r =>
        r.url === baseUrl && r.method === 'GET'
      );
      req.flush(
        { success: false, message: 'Cliente no encontrado con clienteId: noexiste' },
        { status: 404, statusText: 'Not Found' }
      );

      expect(errorRecibido.status).toBe(404);
    });

    it('debe propagar error 500 ante error interno del servidor', () => {
      let errorRecibido: any;

      service.generarReporte('mariana456', '2022-01-01', '2022-12-31')
        .subscribe({
          error: err => errorRecibido = err
        });

      const req = httpMock.expectOne(r =>
        r.url === baseUrl && r.method === 'GET'
      );
      req.flush(
        { success: false, message: 'Error interno del servidor' },
        { status: 500, statusText: 'Internal Server Error' }
      );

      expect(errorRecibido.status).toBe(500);
    });

    it('debe construir parámetro fecha para mismo día', () => {
      service.generarReporte('jose123', '2022-05-15', '2022-05-15')
        .subscribe();

      const req = httpMock.expectOne(r =>
        r.url === baseUrl && r.method === 'GET'
      );

      // ✅ Mismo día — inicio y fin iguales
      expect(req.request.params.get('fecha')).toBe('2022-05-15,2022-05-15');
      req.flush({ success: true, data: mockEstadoCuentaVacio });
    });
  });
});
