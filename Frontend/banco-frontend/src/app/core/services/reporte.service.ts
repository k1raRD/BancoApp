import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { EstadoCuentaResponse } from '../models/reporte.model';

@Injectable({ providedIn: 'root' })
export class ReporteService {
  private readonly url = `${environment.apiUrl}/reportes`;

  constructor(private readonly http: HttpClient) {}

 generarReporte(clienteId: string, fechaInicio: string, fechaFin: string): Observable<EstadoCuentaResponse> {
  return this.http.get<ApiResponse<EstadoCuentaResponse>>(this.url, {
    params: { fecha: `${fechaInicio},${fechaFin}`, cliente: clienteId }
  }).pipe(map(res => res.data));
}
}
