import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { Cliente, ClienteRequest } from '../models/cliente.model';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private readonly url = `${environment.apiUrl}/clientes`;

  constructor(private readonly http: HttpClient) {}

  getAll(): Observable<Cliente[]> {
    return this.http.get<ApiResponse<Cliente[]>>(this.url)
      .pipe(map(res => res.data));
  }

  getById(clienteId: string): Observable<Cliente> {
    return this.http.get<ApiResponse<Cliente>>(`${this.url}/${clienteId}`)
      .pipe(map(res => res.data));
  }

  create(request: ClienteRequest): Observable<Cliente> {
    return this.http.post<ApiResponse<Cliente>>(this.url, request)
      .pipe(map(res => res.data));
  }

  update(clienteId: string, request: ClienteRequest): Observable<Cliente> {
    return this.http.put<ApiResponse<Cliente>>(`${this.url}/${clienteId}`, request)
      .pipe(map(res => res.data));
  }

  patch(clienteId: string, request: Partial<ClienteRequest>): Observable<Cliente> {
    return this.http.patch<ApiResponse<Cliente>>(`${this.url}/${clienteId}`, request)
      .pipe(map(res => res.data));
  }

  delete(clienteId: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${clienteId}`);
  }
}
