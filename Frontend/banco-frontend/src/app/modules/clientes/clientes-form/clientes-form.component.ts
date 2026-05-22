import { Component, Input, Output, EventEmitter, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ClienteService } from '../../../core/services/cliente.service';
import { Cliente, ClienteRequest } from '../../../core/models/cliente.model';

@Component({
  selector: 'app-clientes-form',
  templateUrl: './clientes-form.component.html',
  styleUrls: ['./clientes-form.component.css']
})
export class ClientesFormComponent implements OnInit, OnChanges {

  @Input() cliente: Cliente | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  form!: FormGroup;
  submitting = false;

  constructor(
    private readonly fb: FormBuilder,
    private readonly clienteService: ClienteService
  ) {}

  ngOnInit(): void {
    this.buildForm();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['cliente'] && this.form) {
      this.patchForm();
    }
  }

  private buildForm(): void {
    this.form = this.fb.group({
      clienteId:      ['', [Validators.required]],
      nombre:         ['', [Validators.required, Validators.minLength(3)]],
      genero:         ['', [Validators.required]],
      edad:           ['', [Validators.required, Validators.min(0), Validators.max(150)]],
      identificacion: ['', [Validators.required]],
      direccion:      ['', [Validators.required]],
      telefono:       ['', [Validators.required, Validators.pattern(/^[0-9]{7,15}$/)]],
      contrasena:     ['', [Validators.required, Validators.minLength(4)]],
      estado:         [true, [Validators.required]]
    });

    this.patchForm();
  }

  private patchForm(): void {
    if (this.cliente) {
      this.form.patchValue(this.cliente);
      // En edición clienteId no se puede cambiar
      this.form.get('clienteId')?.disable();
      // Contraseña no requerida en edición
      this.form.get('contrasena')?.clearValidators();
      this.form.get('contrasena')?.updateValueAndValidity();
    } else {
      this.form.get('clienteId')?.enable();
      this.form.get('contrasena')?.setValidators([
        Validators.required,
        Validators.minLength(4)
      ]);
      this.form.get('contrasena')?.updateValueAndValidity();
      this.form.reset({ estado: true });
    }
  }

  // Helpers para el template
  isInvalid(field: string): boolean {
    const control = this.form.get(field);
    return !!(control?.invalid && control?.touched);
  }

  getError(field: string): string {
    const control = this.form.get(field);
    if (!control?.errors) return '';
    if (control.errors['required'])  return 'Este campo es obligatorio';
    if (control.errors['minlength']) return `Mínimo ${control.errors['minlength'].requiredLength} caracteres`;
    if (control.errors['min'])       return 'Valor mínimo no válido';
    if (control.errors['max'])       return 'Valor máximo no válido';
    if (control.errors['pattern'])   return 'Formato no válido';
    return 'Campo inválido';
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting = true;
    const value = this.form.getRawValue(); // getRawValue incluye campos disabled
    const request: ClienteRequest = { ...value };

    const operation$ = this.cliente
      ? this.clienteService.update(this.cliente.clienteId, request)
      : this.clienteService.create(request);

    operation$.subscribe({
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
