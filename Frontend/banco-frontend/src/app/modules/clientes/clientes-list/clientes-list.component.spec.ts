import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { of } from 'rxjs';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ClientesListComponent } from './clientes-list.component';
import { ClienteService } from '../../../core/services/cliente.service';

import { Cliente } from '../../../core/models/cliente.model';
import { NotificationService } from '../../../shared/components/notification/notification.service';

const mockClientes: Cliente[] = [
  {
    clienteId: 'jose123', nombre: 'Jose Lema',
    genero: 'Masculino', edad: 30,
    identificacion: '1001', direccion: 'Otavalo',
    telefono: '098254785', estado: true
  },
  {
    clienteId: 'mariana456', nombre: 'Marianela Montalvo',
    genero: 'Femenino', edad: 28,
    identificacion: '1002', direccion: 'Amazonas',
    telefono: '097548965', estado: true
  }
];

describe('ClientesListComponent', () => {
  let component: ClientesListComponent;
  let fixture: ComponentFixture<ClientesListComponent>;
  let clienteService: jest.Mocked<ClienteService>;
  let notificationService: jest.Mocked<NotificationService>;

  beforeEach(async () => {
    const clienteServiceMock: jest.Mocked<ClienteService> = {
      getAll:  jest.fn().mockReturnValue(of(mockClientes)),
      getById: jest.fn(),
      create:  jest.fn(),
      update:  jest.fn(),
      patch:   jest.fn(),
      delete:  jest.fn()
    } as any;

    const notificationServiceMock: jest.Mocked<NotificationService> = {
      success: jest.fn(),
      error:   jest.fn(),
      remove:  jest.fn()
    } as any;

    await TestBed.configureTestingModule({
      declarations: [ClientesListComponent],
      imports: [ReactiveFormsModule],
      providers: [
        { provide: ClienteService,      useValue: clienteServiceMock },
        { provide: NotificationService, useValue: notificationServiceMock }
      ],
      schemas: [NO_ERRORS_SCHEMA]
    }).compileComponents();

    clienteService      = TestBed.inject(ClienteService) as jest.Mocked<ClienteService>;
    notificationService = TestBed.inject(NotificationService) as jest.Mocked<NotificationService>;

    fixture   = TestBed.createComponent(ClientesListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  describe('Inicialización', () => {
    it('debe crear el componente', () => {
      expect(component).toBeTruthy();
    });

    it('debe cargar clientes al iniciar', () => {
      expect(clienteService.getAll).toHaveBeenCalledTimes(1);
      expect(component.clientes.length).toBe(2);
      expect(component.filteredClientes.length).toBe(2);
    });

    it('debe setear loading en false después de cargar', () => {
      expect(component.loading).toBe(false);
    });
  });

  describe('Búsqueda', () => {
    it('debe filtrar por nombre', fakeAsync(() => {
      component.searchControl.setValue('jose');
      tick(300);
      expect(component.filteredClientes.length).toBe(1);
      expect(component.filteredClientes[0].clienteId).toBe('jose123');
    }));

    it('debe mostrar todos cuando el término está vacío', fakeAsync(() => {
      component.searchControl.setValue('jose');
      tick(300);
      component.searchControl.setValue('');
      tick(300);
      expect(component.filteredClientes.length).toBe(2);
    }));

    it('debe filtrar por identificación', fakeAsync(() => {
      component.searchControl.setValue('1002');
      tick(300);
      expect(component.filteredClientes.length).toBe(1);
      expect(component.filteredClientes[0].clienteId).toBe('mariana456');
    }));
  });

  describe('Modal', () => {
    it('debe abrir modal de creación con selectedCliente null', () => {
      component.openCreate();
      expect(component.showForm).toBe(true);
      expect(component.selectedCliente).toBeNull();
    });

    it('debe abrir modal de edición con el cliente seleccionado', () => {
      component.openEdit(mockClientes[0]);
      expect(component.showForm).toBe(true);
      expect(component.selectedCliente?.clienteId).toBe('jose123');
    });

    it('debe cerrar el modal', () => {
      component.openCreate();
      component.closeForm();
      expect(component.showForm).toBe(false);
      expect(component.selectedCliente).toBeNull();
    });
  });

  describe('Eliminar', () => {
    it('debe abrir dialog de confirmación', () => {
      component.delete(mockClientes[0]);
      expect(component.showDialog).toBe(true);
      expect(component.dialogTitle).toBe('Eliminar cliente');
    });

    it('debe eliminar cliente al confirmar', () => {
      clienteService.delete.mockReturnValue(of(void 0));
      component.delete(mockClientes[0]);
      component.onDialogConfirmed();
      expect(clienteService.delete).toHaveBeenCalledWith('jose123');
      expect(notificationService.success).toHaveBeenCalledWith('Cliente eliminado');
    });

    it('no debe eliminar al cancelar', () => {
      component.delete(mockClientes[0]);
      component.onDialogCancelled();
      expect(clienteService.delete).not.toHaveBeenCalled();
      expect(component.showDialog).toBe(false);
    });
  });
});
