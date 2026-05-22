import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { of } from 'rxjs';
import { ClientesFormComponent } from './clientes-form.component';
import { ClienteService } from '../../../core/services/cliente.service';
import { Cliente } from '../../../core/models/cliente.model';

const mockCliente: Cliente = {
  clienteId: 'jose123', nombre: 'Jose Lema',
  genero: 'Masculino', edad: 30,
  identificacion: '1001', direccion: 'Otavalo',
  telefono: '098254785', estado: true
};

describe('ClientesFormComponent', () => {
  let component: ClientesFormComponent;
  let fixture: ComponentFixture<ClientesFormComponent>;
  let clienteService: jest.Mocked<ClienteService>;

  beforeEach(async () => {
    const clienteServiceMock: jest.Mocked<ClienteService> = {
      create: jest.fn(),
      update: jest.fn(),
      getAll: jest.fn().mockReturnValue(of([])),
      getById: jest.fn(),
      patch: jest.fn(),
      delete: jest.fn()
    } as any;

    await TestBed.configureTestingModule({
      declarations: [ClientesFormComponent],
      imports: [ReactiveFormsModule],
      providers: [
        { provide: ClienteService, useValue: clienteServiceMock }
      ]
    }).compileComponents();

    clienteService = TestBed.inject(ClienteService) as jest.Mocked<ClienteService>;
    fixture        = TestBed.createComponent(ClientesFormComponent);
    component      = fixture.componentInstance;
    fixture.detectChanges();
  });

  describe('Formulario vacío — creación', () => {
    it('debe crear el formulario', () => {
      expect(component.form).toBeTruthy();
    });

    it('debe ser inválido cuando está vacío', () => {
      expect(component.form.invalid).toBe(true);
    });

    it('no debe enviar si el formulario es inválido', () => {
      component.submit();
      expect(clienteService.create).not.toHaveBeenCalled();
    });

    it('debe marcar todos los campos como touched al submit inválido', () => {
      component.submit();
      expect(component.form.get('nombre')?.touched).toBe(true);
    });

    it('debe crear cliente cuando el formulario es válido', () => {
      clienteService.create.mockReturnValue(of(mockCliente));
      const savedSpy = jest.spyOn(component.saved, 'emit');

      component.form.patchValue({
        clienteId: 'jose123', nombre: 'Jose Lema',
        genero: 'Masculino', edad: 30,
        identificacion: '1001', direccion: 'Otavalo',
        telefono: '098254785', contrasena: '1234',
        estado: true
      });

      component.submit();

      expect(clienteService.create).toHaveBeenCalled();
      expect(savedSpy).toHaveBeenCalled();
    });
  });

  describe('Formulario con cliente — edición', () => {
    beforeEach(() => {
      component.cliente = mockCliente;
      component.ngOnChanges({
        cliente: {
          currentValue: mockCliente,
          previousValue: null,
          firstChange: true,
          isFirstChange: () => true
        }
      });
    });

    it('debe patchear el formulario con los datos del cliente', () => {
      expect(component.form.get('nombre')?.value).toBe('Jose Lema');
    });

    it('debe deshabilitar clienteId en edición', () => {
      expect(component.form.get('clienteId')?.disabled).toBe(true);
    });

    it('debe actualizar cliente en edición', () => {
      clienteService.update.mockReturnValue(of(mockCliente));
      const savedSpy = jest.spyOn(component.saved, 'emit');

      component.submit();

      expect(clienteService.update)
        .toHaveBeenCalledWith('jose123', expect.any(Object));
      expect(savedSpy).toHaveBeenCalled();
    });
  });

  describe('Validaciones', () => {
    it('isInvalid debe retornar true cuando campo es inválido y tocado', () => {
      component.form.get('nombre')?.markAsTouched();
      expect(component.isInvalid('nombre')).toBe(true);
    });

    it('getError debe retornar mensaje correcto para required', () => {
      component.form.get('nombre')?.markAsTouched();
      expect(component.getError('nombre')).toBe('Este campo es obligatorio');
    });

    it('debe emitir cancelled al llamar cancel()', () => {
      const cancelSpy = jest.spyOn(component.cancelled, 'emit');
      component.cancel();
      expect(cancelSpy).toHaveBeenCalled();
    });
  });
});
