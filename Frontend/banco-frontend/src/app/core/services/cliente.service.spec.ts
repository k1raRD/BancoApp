import { TestBed } from '@angular/core/testing';
import {
  HttpClientTestingModule,
  HttpTestingController
} from '@angular/common/http/testing';
import { ClienteService } from './cliente.service';
import { environment } from '../../../environments/environment';
import { Cliente, ClienteRequest } from '../models/cliente.model';

// ── Datos de prueba ──────────────────────────────────────────

const mockCliente: Cliente = {
  clienteId:      'jose123',
  nombre:         'Jose Lema',
  genero:         'Masculino',
  edad:           30,
  identificacion: '1001',
  direccion:      'Otavalo sn y principal',
  telefono:       '098254785',
  estado:         true
};

const mockClienteRequest: ClienteRequest = {
  clienteId:      'jose123',
  nombre:         'Jose Lema',
  genero:         'Masculino',
  edad:           30,
  identificacion: '1001',
  direccion:      'Otavalo sn y principal',
  telefono:       '098254785',
  contrasena:     '1234',
  estado:         true
};

const mockClientes: Cliente[] = [
  mockCliente,
  {
    clienteId:      'mariana456',
    nombre:         'Marianela Montalvo',
    genero:         'Femenino',
    edad:           28,
    identificacion: '1002',
    direccion:      'Amazonas y NNUU',
    telefono:       '097548965',
    estado:         true
  },
  {
    clienteId:      'juan789',
    nombre:         'Juan Osorio',
    genero:         'Masculino',
    edad:           35,
    identificacion: '1003',
    direccion:      '13 junio y Equinoccial',
    telefono:       '098874587',
    estado:         true
  }
];

// ── Suite principal ──────────────────────────────────────────

describe('ClienteService', () => {
  let service: ClienteService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiUrl}/clientes`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ClienteService]
    });

    service  = TestBed.inject(ClienteService);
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

  // ── getAll ─────────────────────────────────────────────────

  describe('getAll()', () => {
    it('debe retornar lista de clientes', () => {
      service.getAll().subscribe(clientes => {
        expect(clientes.length).toBe(3);
        expect(clientes[0].clienteId).toBe('jose123');
        expect(clientes[1].clienteId).toBe('mariana456');
        expect(clientes[2].clienteId).toBe('juan789');
      });

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.method).toBe('GET');
      req.flush({ success: true, data: mockClientes });
    });

    it('debe retornar lista vacía cuando no hay clientes', () => {
      service.getAll().subscribe(clientes => {
        expect(clientes.length).toBe(0);
        expect(clientes).toEqual([]);
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush({ success: true, data: [] });
    });

    it('debe hacer GET a la URL base correcta', () => {
      service.getAll().subscribe();

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.url).toBe(baseUrl);
      expect(req.request.body).toBeNull();
      req.flush({ success: true, data: [] });
    });

    it('debe mapear correctamente los datos del response', () => {
      service.getAll().subscribe(clientes => {
        const jose = clientes.find(c => c.clienteId === 'jose123');
        expect(jose?.nombre).toBe('Jose Lema');
        expect(jose?.genero).toBe('Masculino');
        expect(jose?.edad).toBe(30);
        expect(jose?.estado).toBe(true);
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush({ success: true, data: mockClientes });
    });
  });

  // ── getById ────────────────────────────────────────────────

  describe('getById()', () => {
    it('debe retornar cliente por clienteId', () => {
      service.getById('jose123').subscribe(cliente => {
        expect(cliente.clienteId).toBe('jose123');
        expect(cliente.nombre).toBe('Jose Lema');
        expect(cliente.identificacion).toBe('1001');
      });

      const req = httpMock.expectOne(`${baseUrl}/jose123`);
      expect(req.request.method).toBe('GET');
      req.flush({ success: true, data: mockCliente });
    });

    it('debe construir URL correcta con el clienteId', () => {
      service.getById('mariana456').subscribe();

      const req = httpMock.expectOne(`${baseUrl}/mariana456`);
      expect(req.request.url).toBe(`${baseUrl}/mariana456`);
      req.flush({ success: true, data: mockClientes[1] });
    });

    it('debe propagar error 404 cuando el cliente no existe', () => {
      let errorRecibido: any;

      service.getById('noexiste').subscribe({
        error: err => errorRecibido = err
      });

      const req = httpMock.expectOne(`${baseUrl}/noexiste`);
      req.flush(
        { success: false, message: 'Cliente no encontrado con clienteId: noexiste' },
        { status: 404, statusText: 'Not Found' }
      );

      expect(errorRecibido.status).toBe(404);
    });
  });

  // ── create ─────────────────────────────────────────────────

  describe('create()', () => {
    it('debe crear un cliente y retornarlo', () => {
      service.create(mockClienteRequest).subscribe(cliente => {
        expect(cliente.clienteId).toBe('jose123');
        expect(cliente.nombre).toBe('Jose Lema');
        expect(cliente.estado).toBe(true);
      });

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(mockClienteRequest);
      req.flush({ success: true, data: mockCliente });
    });

    it('debe enviar todos los campos requeridos en el body', () => {
      service.create(mockClienteRequest).subscribe();

      const req = httpMock.expectOne(baseUrl);
      const body = req.request.body;

      expect(body.clienteId).toBe('jose123');
      expect(body.nombre).toBe('Jose Lema');
      expect(body.genero).toBe('Masculino');
      expect(body.edad).toBe(30);
      expect(body.identificacion).toBe('1001');
      expect(body.direccion).toBe('Otavalo sn y principal');
      expect(body.telefono).toBe('098254785');
      expect(body.contrasena).toBe('1234');
      expect(body.estado).toBe(true);

      req.flush({ success: true, data: mockCliente });
    });

    it('debe propagar error 409 cuando el clienteId ya existe', () => {
      let errorRecibido: any;

      service.create(mockClienteRequest).subscribe({
        error: err => errorRecibido = err
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush(
        { success: false, message: 'Ya existe un cliente con clienteId: jose123' },
        { status: 409, statusText: 'Conflict' }
      );

      expect(errorRecibido.status).toBe(409);
    });

    it('debe propagar error 400 cuando los datos son inválidos', () => {
      let errorRecibido: any;

      service.create(mockClienteRequest).subscribe({
        error: err => errorRecibido = err
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush(
        { success: false, message: 'Error de validación', data: { nombre: 'El nombre es obligatorio' } },
        { status: 400, statusText: 'Bad Request' }
      );

      expect(errorRecibido.status).toBe(400);
    });
  });

  // ── update ─────────────────────────────────────────────────

  describe('update()', () => {
    it('debe actualizar cliente y retornarlo', () => {
      const requestActualizado: ClienteRequest = {
        ...mockClienteRequest,
        direccion: 'Nueva dirección 123'
      };

      const clienteActualizado: Cliente = {
        ...mockCliente,
        direccion: 'Nueva dirección 123'
      };

      service.update('jose123', requestActualizado).subscribe(cliente => {
        expect(cliente.clienteId).toBe('jose123');
        expect(cliente.direccion).toBe('Nueva dirección 123');
      });

      const req = httpMock.expectOne(`${baseUrl}/jose123`);
      expect(req.request.method).toBe('PUT');
      expect(req.request.body).toEqual(requestActualizado);
      req.flush({ success: true, data: clienteActualizado });
    });

    it('debe construir URL correcta para el PUT', () => {
      service.update('mariana456', mockClienteRequest).subscribe();

      const req = httpMock.expectOne(`${baseUrl}/mariana456`);
      expect(req.request.url).toBe(`${baseUrl}/mariana456`);
      expect(req.request.method).toBe('PUT');
      req.flush({ success: true, data: mockCliente });
    });

    it('debe propagar error 404 cuando el cliente no existe', () => {
      let errorRecibido: any;

      service.update('noexiste', mockClienteRequest).subscribe({
        error: err => errorRecibido = err
      });

      const req = httpMock.expectOne(`${baseUrl}/noexiste`);
      req.flush(
        { success: false, message: 'Cliente no encontrado' },
        { status: 404, statusText: 'Not Found' }
      );

      expect(errorRecibido.status).toBe(404);
    });
  });

  // ── patch ──────────────────────────────────────────────────

  describe('patch()', () => {
    it('debe actualizar parcialmente un cliente', () => {
      const patchRequest: Partial<ClienteRequest> = {
        estado: false
      };

      const clienteInactivo: Cliente = {
        ...mockCliente,
        estado: false
      };

      service.patch('jose123', patchRequest).subscribe(cliente => {
        expect(cliente.clienteId).toBe('jose123');
        expect(cliente.estado).toBe(false);
      });

      const req = httpMock.expectOne(`${baseUrl}/jose123`);
      expect(req.request.method).toBe('PATCH');
      expect(req.request.body).toEqual(patchRequest);
      req.flush({ success: true, data: clienteInactivo });
    });

    it('debe enviar solo los campos del patch', () => {
      const patchRequest: Partial<ClienteRequest> = {
        telefono: '099999999',
        direccion: 'Dirección actualizada'
      };

      service.patch('jose123', patchRequest).subscribe();

      const req = httpMock.expectOne(`${baseUrl}/jose123`);
      expect(req.request.body).toEqual(patchRequest);
      expect(req.request.body.nombre).toBeUndefined();
      expect(req.request.body.contrasena).toBeUndefined();
      req.flush({ success: true, data: mockCliente });
    });

    it('debe construir URL correcta para el PATCH', () => {
      service.patch('mariana456', { estado: false }).subscribe();

      const req = httpMock.expectOne(`${baseUrl}/mariana456`);
      expect(req.request.url).toBe(`${baseUrl}/mariana456`);
      expect(req.request.method).toBe('PATCH');
      req.flush({ success: true, data: mockClientes[1] });
    });

    it('debe propagar error 404 cuando el cliente no existe', () => {
      let errorRecibido: any;

      service.patch('noexiste', { estado: false }).subscribe({
        error: err => errorRecibido = err
      });

      const req = httpMock.expectOne(`${baseUrl}/noexiste`);
      req.flush(
        { success: false, message: 'Cliente no encontrado' },
        { status: 404, statusText: 'Not Found' }
      );

      expect(errorRecibido.status).toBe(404);
    });
  });

  // ── delete ─────────────────────────────────────────────────

  describe('delete()', () => {
    it('debe eliminar un cliente exitosamente', () => {
      let completado = false;

      service.delete('jose123').subscribe(() => {
        completado = true;
      });

      const req = httpMock.expectOne(`${baseUrl}/jose123`);
      expect(req.request.method).toBe('DELETE');
      req.flush(null);

      expect(completado).toBe(true);
    });

    it('debe construir URL correcta para el DELETE', () => {
      service.delete('mariana456').subscribe();

      const req = httpMock.expectOne(`${baseUrl}/mariana456`);
      expect(req.request.url).toBe(`${baseUrl}/mariana456`);
      expect(req.request.method).toBe('DELETE');
      req.flush(null);
    });

    it('debe propagar error 404 cuando el cliente no existe', () => {
      let errorRecibido: any;

      service.delete('noexiste').subscribe({
        error: err => errorRecibido = err
      });

      const req = httpMock.expectOne(`${baseUrl}/noexiste`);
      req.flush(
        { success: false, message: 'Cliente no encontrado' },
        { status: 404, statusText: 'Not Found' }
      );

      expect(errorRecibido.status).toBe(404);
    });

    it('debe hacer DELETE sin body', () => {
      service.delete('jose123').subscribe();

      const req = httpMock.expectOne(`${baseUrl}/jose123`);
      expect(req.request.body).toBeNull();
      req.flush(null);
    });
  });
});
