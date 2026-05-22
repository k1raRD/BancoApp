import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { Cuenta, CuentaRequest } from '../models/cuenta.model';

@Injectable({ providedIn: 'root' })
export class CuentaService {
  private readonly url = `${environment.apiUrl}/cuentas`;

  constructor(private readonly http: HttpClient) {}

  getAll(): Observable<Cuenta[]> {
    return this.http.get<ApiResponse<Cuenta[]>>(this.url)
      .pipe(map(res => res.data));
  }

  getByNumero(numeroCuenta: string): Observable<Cuenta> {
    return this.http.get<ApiResponse<Cuenta>>(`${this.url}/${numeroCuenta}`)
      .pipe(map(res => res.data));
  }

  create(request: CuentaRequest): Observable<Cuenta> {
    return this.http.post<ApiResponse<Cuenta>>(this.url, request)
      .pipe(map(res => res.data));
  }

  update(numeroCuenta: string, request: CuentaRequest): Observable<Cuenta> {
    return this.http.put<ApiResponse<Cuenta>>(`${this.url}/${numeroCuenta}`, request)
      .pipe(map(res => res.data));
  }

  delete(numeroCuenta: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${numeroCuenta}`);
  }
}
