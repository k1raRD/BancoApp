import { Component, OnInit, OnDestroy } from '@angular/core';
import { Subject } from 'rxjs';
import { takeUntil, debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { FormControl } from '@angular/forms';
import { ClienteService } from '../../../core/services/cliente.service';
import { NotificationService } from '../../../shared/components/notification/notification.service';
import { Cliente } from '../../../core/models/cliente.model';

@Component({
  selector: 'app-clientes-list',
  templateUrl: './clientes-list.component.html',
  styleUrls: ['./clientes-list.component.css']
})
export class ClientesListComponent implements OnInit, OnDestroy {

  public clientes: Cliente[] = [];
  public filteredClientes: Cliente[] = [];
  public loading = false;
  public showForm = false;
  public selectedCliente: Cliente | null = null;
  public searchControl = new FormControl('');

  showDialog    = false;
  dialogTitle   = '';
  dialogMessage = '';
  private pendingDelete: Cliente | null = null;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly clienteService: ClienteService,
    private readonly notificationService: NotificationService
  ) {}

  ngOnInit(): void {
    this.loadClientes();
    this.setupSearch();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadClientes(): void {
    this.loading = true;
    this.clienteService.getAll()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (clientes) => {
          this.clientes = clientes;
          this.filteredClientes = clientes;
          this.loading = false;
        },
        error: () => this.loading = false
      });
  }

  private setupSearch(): void {
    this.searchControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      takeUntil(this.destroy$)
    ).subscribe(term => this.filter(term ?? ''));
  }

  private filter(term: string): void {
    const lower = term.toLowerCase().trim();
    this.filteredClientes = !lower
      ? this.clientes
      : this.clientes.filter(c =>
          c.nombre.toLowerCase().includes(lower) ||
          c.clienteId.toLowerCase().includes(lower) ||
          c.identificacion.toLowerCase().includes(lower)
        );
  }

  openCreate(): void {
    this.selectedCliente = null;
    this.showForm = true;
  }

  openEdit(cliente: Cliente): void {
    this.selectedCliente = { ...cliente };
    this.showForm = true;
  }

  closeForm(): void {
    this.showForm = false;
    this.selectedCliente = null;
  }

  onSaved(): void {
    this.closeForm();
    this.loadClientes();
    this.notificationService.success(
      this.selectedCliente ? 'Cliente actualizado' : 'Cliente creado'
    );
  }

  delete(cliente: Cliente): void {
    this.pendingDelete  = cliente;
    this.dialogTitle    = 'Eliminar cliente';
    this.dialogMessage  = `¿Estás seguro que deseas eliminar a ${cliente.nombre}? Esta acción eliminará todos sus datos.`;
    this.showDialog     = true;
  }

  onDialogConfirmed(): void {
    if (!this.pendingDelete) return;

    this.clienteService.delete(this.pendingDelete.clienteId)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          this.notificationService.success('Cliente eliminado');
          this.loadClientes();
        }
      });

    this.closeDialog();
  }

  onDialogCancelled(): void { this.closeDialog(); }

  private closeDialog(): void {
    this.showDialog    = false;
    this.pendingDelete = null;
  }
}
