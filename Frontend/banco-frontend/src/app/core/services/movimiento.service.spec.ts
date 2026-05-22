import { TestBed } from '@angular/core/testing';
import {
  HttpClientTestingModule,
  HttpTestingController
} from '@angular/common/http/testing';
import { MovimientoService } from './movimiento.service';
import { environment } from '../../../environments/environment';
import { Movimiento } from '../models/movimiento.model';

const mockMovimiento: Movimiento = {
  id: 1,
  fecha: '2022-10-02T00:00:00',
  tipoMovimiento: 'CREDITO',
  valor: 600,
  saldo: 700,
  numeroCuenta: '225487'
};

describe('MovimientoService', () => {
  let service: MovimientoService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [MovimientoService]
    });

    service  = TestBed.inject(MovimientoService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify(); // verifica que no haya requests pendientes
  });

  it('debe crearse', () => {
    expect(service).toBeTruthy();
  });

  describe('getAll()', () => {
    it('debe retornar lista de movimientos', () => {
      service.getAll().subscribe(movimientos => {
        expect(movimientos.length).toBe(1);
        expect(movimientos[0].numeroCuenta).toBe('225487');
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/movimientos`);
      expect(req.request.method).toBe('GET');
      req.flush({ success: true, data: [mockMovimiento] });
    });
  });

  describe('create()', () => {
    it('debe crear un movimiento', () => {
      const request = {
        tipoMovimiento: 'CREDITO' as const,
        valor: 600,
        numeroCuenta: '225487'
      };

      service.create(request).subscribe(mov => {
        expect(mov.id).toBe(1);
        expect(mov.valor).toBe(600);
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/movimientos`);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(request);
      req.flush({ success: true, data: mockMovimiento });
    });
  });

  describe('delete()', () => {
    it('debe eliminar un movimiento', () => {
      service.delete(1).subscribe(() => {
        expect(true).toBe(true);
      });

      const req = httpMock.expectOne(`${environment.apiUrl}/movimientos/1`);
      expect(req.request.method).toBe('DELETE');
      req.flush(null);
    });
  });
});
