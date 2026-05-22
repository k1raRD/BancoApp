import { Component, OnInit, OnDestroy, Output, EventEmitter } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { MovimientoService } from '../../../core/services/movimiento.service';
import { CuentaService } from '../../../core/services/cuenta.service';
import { MovimientoRequest } from '../../../core/models/movimiento.model';
import { Cuenta } from '../../../core/models/cuenta.model';

@Component({
  selector: 'app-movimientos-form',
  templateUrl: './movimientos-form.component.html',
  styleUrls: ['./movimientos-form.component.css']
})
export class MovimientosFormComponent implements OnInit, OnDestroy {

  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  form!: FormGroup;
  submitting = false;
  cuentas: Cuenta[] = [];
  cuentaSeleccionada: Cuenta | null = null;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly fb: FormBuilder,
    private readonly movimientoService: MovimientoService,
    private readonly cuentaService: CuentaService
  ) {}

  ngOnInit(): void {
    this.buildForm();
    this.loadCuentas();
    this.watchCuenta();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private buildForm(): void {
    this.form = this.fb.group({
      numeroCuenta:   ['', [Validators.required]],
      tipoMovimiento: ['', [Validators.required]],
      valor:          ['', [Validators.required, Validators.min(0.01)]]
    });
  }

  private loadCuentas(): void {
    this.cuentaService.getAll()
      .pipe(takeUntil(this.destroy$))
      .subscribe(cuentas => this.cuentas = cuentas.filter(c => c.estado));
  }

  // Muestra el saldo disponible de la cuenta seleccionada
  private watchCuenta(): void {
    this.form.get('numeroCuenta')?.valueChanges
      .pipe(takeUntil(this.destroy$))
      .subscribe(numero => {
        this.cuentaSeleccionada = this.cuentas
          .find(c => c.numeroCuenta === numero) ?? null;
      });
  }

  isInvalid(field: string): boolean {
    const control = this.form.get(field);
    return !!(control?.invalid && control?.touched);
  }

  getError(field: string): string {
    const control = this.form.get(field);
    if (!control?.errors) return '';
    if (control.errors['required']) return 'Este campo es obligatorio';
    if (control.errors['min'])      return 'El valor debe ser mayor a 0';
    return 'Campo inválido';
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting = true;
    const request: MovimientoRequest = this.form.getRawValue();

    this.movimientoService.create(request)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          this.submitting = false;
          this.saved.emit();
          this.cuentaSeleccionada = null;
        },
        error: () => this.submitting = false
      });
  }

  cancel(): void {
    this.cancelled.emit();
  }
}
