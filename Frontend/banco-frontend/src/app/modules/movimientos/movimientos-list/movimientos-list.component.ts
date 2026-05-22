import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormControl } from '@angular/forms';
import { Subject } from 'rxjs';
import { takeUntil, debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { MovimientoService } from '../../../core/services/movimiento.service';
import { NotificationService } from '../../../shared/components/notification/notification.service';
import { Movimiento } from '../../../core/models/movimiento.model';

@Component({
  selector: 'app-movimientos-list',
  templateUrl: './movimientos-list.component.html',
  styleUrls: ['./movimientos-list.component.css']
})
export class MovimientosListComponent implements OnInit, OnDestroy {

  movimientos: Movimiento[] = [];
  filteredMovimientos: Movimiento[] = [];
  loading = false;
  showForm = false;
  searchControl = new FormControl('');

  showDialog    = false;
  dialogTitle   = '';
  dialogMessage = '';
  private pendingDelete: Movimiento | null = null;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly movimientoService: MovimientoService,
    private readonly notificationService: NotificationService
  ) {}

  ngOnInit(): void {
    this.loadMovimientos();
    this.setupSearch();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadMovimientos(): void {
    this.loading = true;
    this.movimientoService.getAll()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (movimientos) => {
          this.movimientos = movimientos;
          this.filteredMovimientos = movimientos;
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
    this.filteredMovimientos = !lower
      ? this.movimientos
      : this.movimientos.filter(m =>
          m.numeroCuenta.toLowerCase().includes(lower) ||
          m.tipoMovimiento.toLowerCase().includes(lower)
        );
  }

  openCreate(): void {
    this.showForm = true;
  }

  closeForm(): void {
    this.showForm = false;
  }

  onSaved(): void {
    this.closeForm();
    this.loadMovimientos();
    this.notificationService.success('Movimiento registrado exitosamente');
  }

  delete(movimiento: Movimiento): void {
    this.pendingDelete  = movimiento;
    this.dialogTitle    = 'Eliminar movimiento';
    this.dialogMessage  = `¿Estás seguro que deseas eliminar el movimiento #${movimiento.id}? Esta acción no se puede deshacer.`;
    this.showDialog     = true;
  }

  onDialogConfirmed(): void {
    if (!this.pendingDelete) return;

    this.movimientoService.delete(this.pendingDelete.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          this.notificationService.success('Movimiento eliminado');
          this.loadMovimientos();
        }
      });

    this.closeDialog();
  }

  onDialogCancelled(): void {
    this.closeDialog();
  }

  isDebito(movimiento: Movimiento): boolean {
    return movimiento.tipoMovimiento === 'DEBITO';
  }

  private closeDialog(): void {
    this.showDialog     = false;
    this.pendingDelete  = null;
  }
}
