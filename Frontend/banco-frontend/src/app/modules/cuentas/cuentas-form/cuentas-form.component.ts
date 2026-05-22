import { Component, Input, Output, EventEmitter, OnInit, OnChanges, SimpleChanges, OnDestroy } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CuentaService } from '../../../core/services/cuenta.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { Cuenta, CuentaRequest } from '../../../core/models/cuenta.model';
import { Cliente } from '../../../core/models/cliente.model';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';

@Component({
  selector: 'app-cuentas-form',
  templateUrl: './cuentas-form.component.html',
  styleUrls: ['./cuentas-form.component.css']
})
export class CuentasFormComponent implements OnInit, OnChanges, OnDestroy {

  @Input() cuenta: Cuenta | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  form!: FormGroup;
  submitting = false;
  clientes: Cliente[] = [];

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly fb: FormBuilder,
    private readonly cuentaService: CuentaService,
    private readonly clienteService: ClienteService
  ) {}

  ngOnInit(): void {
    this.buildForm();
    this.loadClientes();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['cuenta'] && this.form) {
      this.patchForm();
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private loadClientes(): void {
    this.clienteService.getAll()
      .pipe(takeUntil(this.destroy$))
      .subscribe(clientes => this.clientes = clientes);
  }

  private buildForm(): void {
    this.form = this.fb.group({
      numeroCuenta: ['', [Validators.required]],
      tipoCuenta:   ['', [Validators.required]],
      saldoInicial: ['', [Validators.required, Validators.min(0)]],
      estado:       [true, [Validators.required]],
      clienteId:    ['', [Validators.required]]
    });

    this.patchForm();
  }

  private patchForm(): void {
    if (this.cuenta) {
      this.form.patchValue(this.cuenta);
      this.form.get('numeroCuenta')?.disable();
      this.form.get('saldoInicial')?.disable();
    } else {
      this.form.get('numeroCuenta')?.enable();
      this.form.get('saldoInicial')?.enable();
      this.form.reset({ estado: true });
    }
  }

  isInvalid(field: string): boolean {
    const control = this.form.get(field);
    return !!(control?.invalid && control?.touched);
  }

  getError(field: string): string {
    const control = this.form.get(field);
    if (!control?.errors) return '';
    if (control.errors['required']) return 'Este campo es obligatorio';
    if (control.errors['min'])      return 'El valor no puede ser negativo';
    return 'Campo inválido';
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting = true;
    const value = this.form.getRawValue();
    const request: CuentaRequest = { ...value };

    const operation$ = this.cuenta
      ? this.cuentaService.update(this.cuenta.numeroCuenta, request)
      : this.cuentaService.create(request);

    operation$.pipe(takeUntil(this.destroy$)).subscribe({
      next: () => {
        this.submitting = false;
        this.saved.emit();
      },
      error: () => this.submitting = false
    });
  }

  cancel(): void {
    this.cancelled.emit();
  }
}
