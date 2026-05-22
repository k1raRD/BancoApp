import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormControl } from '@angular/forms';
import { Subject } from 'rxjs';
import { takeUntil, debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { CuentaService } from '../../../core/services/cuenta.service';
import { NotificationService } from '../../../shared/components/notification/notification.service';
import { Cuenta } from '../../../core/models/cuenta.model';

@Component({
  selector: 'app-cuentas-list',
  templateUrl: './cuentas-list.component.html',
  styleUrls: ['./cuentas-list.component.css']
})
export class CuentasListComponent implements OnInit, OnDestroy {

  cuentas: Cuenta[] = [];
  filteredCuentas: Cuenta[] = [];
  loading = false;
  showForm = false;
  selectedCuenta: Cuenta | null = null;
  searchControl = new FormControl('');

  showDialog    = false;
  dialogTitle   = '';
  dialogMessage = '';
  private pendingDelete: Cuenta | null = null;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly cuentaService: CuentaService,
    private readonly notificationService: NotificationService
  ) {}

  ngOnInit(): void {
    this.loadCuentas();
    this.setupSearch();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadCuentas(): void {
    this.loading = true;
    this.cuentaService.getAll()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (cuentas) => {
          this.cuentas = cuentas;
          this.filteredCuentas = cuentas;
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
    this.filteredCuentas = !lower
      ? this.cuentas
      : this.cuentas.filter(c =>
          c.numeroCuenta.toLowerCase().includes(lower) ||
          c.clienteId.toLowerCase().includes(lower) ||
          c.tipoCuenta.toLowerCase().includes(lower)
        );
  }

  openCreate(): void {
    this.selectedCuenta = null;
    this.showForm = true;
  }

  openEdit(cuenta: Cuenta): void {
    this.selectedCuenta = { ...cuenta };
    this.showForm = true;
  }

  closeForm(): void {
    this.showForm = false;
    this.selectedCuenta = null;
  }

  onSaved(): void {
    this.closeForm();
    this.loadCuentas();
    this.notificationService.success(
      this.selectedCuenta ? 'Cuenta actualizada' : 'Cuenta creada'
    );
  }

  delete(cuenta: Cuenta): void {
    this.pendingDelete  = cuenta;
    this.dialogTitle    = 'Eliminar cuenta';
    this.dialogMessage  = `¿Estás seguro que deseas eliminar la cuenta ${cuenta.numeroCuenta}?`;
    this.showDialog     = true;
  }

  onDialogConfirmed(): void {
    if (!this.pendingDelete) return;

    this.cuentaService.delete(this.pendingDelete.numeroCuenta)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          this.notificationService.success('Cuenta eliminada');
          this.loadCuentas();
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
