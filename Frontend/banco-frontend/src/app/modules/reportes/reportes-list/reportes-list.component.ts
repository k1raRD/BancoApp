import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { ReporteService } from '../../../core/services/reporte.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { EstadoCuentaResponse, Reporte } from '../../../core/models/reporte.model';
import { Cliente } from '../../../core/models/cliente.model';
import { NotificationService } from '../../../shared/components/notification/notification.service';

@Component({
  selector: 'app-reportes-list',
  templateUrl: './reportes-list.component.html',
  styleUrls: ['./reportes-list.component.css']
})
export class ReportesListComponent implements OnInit, OnDestroy {

  form!: FormGroup;
  clientes: Cliente[] = [];
  estadoCuenta: EstadoCuentaResponse | null = null;
  loading  = false;
  searched = false;

  private readonly destroy$ = new Subject<void>();

  get movimientos(): Reporte[] {
    return this.estadoCuenta?.movimientos ?? [];
  }

  get totalCreditos(): number {
    return this.estadoCuenta?.totalCreditos ?? 0;
  }

  get totalDebitos(): number {
    return this.estadoCuenta?.totalDebitos ?? 0;
  }

  get saldoFinal(): number {
    const movs = this.movimientos;
    return movs.length > 0
      ? movs[movs.length - 1].saldoDisponible
      : 0;
  }

  constructor(
    private readonly fb: FormBuilder,
    private readonly reporteService: ReporteService,
    private readonly clienteService: ClienteService,
    private readonly notificationService: NotificationService
  ) {}

  ngOnInit(): void {
    this.buildForm();
    this.loadClientes();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private buildForm(): void {
    const hoy      = new Date().toISOString().split('T')[0];
    const inicioMes = new Date(
      new Date().getFullYear(),
      new Date().getMonth(), 1
    ).toISOString().split('T')[0];

    this.form = this.fb.group({
      clienteId:   ['', [Validators.required]],
      fechaInicio: [inicioMes, [Validators.required]],
      fechaFin:    [hoy,       [Validators.required]]
    }, { validators: this.fechaRangoValidator });
  }

  private fechaRangoValidator(
    group: FormGroup
  ): { [key: string]: boolean } | null {
    const inicio = group.get('fechaInicio')?.value;
    const fin    = group.get('fechaFin')?.value;
    if (inicio && fin && inicio > fin) {
      return { rangoInvalido: true };
    }
    return null;
  }

  private loadClientes(): void {
    this.clienteService.getAll()
      .pipe(takeUntil(this.destroy$))
      .subscribe(clientes => this.clientes = clientes);
  }

  buscar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading     = true;
    this.searched    = true;
    this.estadoCuenta = null;

    const { clienteId, fechaInicio, fechaFin } = this.form.value;

    this.reporteService.generarReporte(clienteId, fechaInicio, fechaFin)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (resultado) => {
          this.estadoCuenta = resultado;
          this.loading      = false;

          if (resultado.movimientos.length === 0) {
            this.notificationService.error(
              'No se encontraron movimientos en el rango de fechas'
            );
          }
        },
        error: () => this.loading = false
      });
  }

  descargarPdf(): void {
    if (!this.estadoCuenta?.pdfBase64) return;

    const base64 = this.estadoCuenta.pdfBase64;
    const binary = atob(base64);
    const bytes  = new Uint8Array(binary.length);

    for (let i = 0; i < binary.length; i++) {
      bytes[i] = binary.charCodeAt(i);
    }

    const blob = new Blob([bytes], { type: 'application/pdf' });
    const url  = URL.createObjectURL(blob);
    const a    = document.createElement('a');
    a.href     = url;
    a.download = `reporte_${this.form.value.clienteId}.pdf`;
    a.click();
    URL.revokeObjectURL(url);

    this.notificationService.success('PDF descargado exitosamente');
  }

  isInvalid(field: string): boolean {
    const control = this.form.get(field);
    return !!(control?.invalid && control?.touched);
  }
}
