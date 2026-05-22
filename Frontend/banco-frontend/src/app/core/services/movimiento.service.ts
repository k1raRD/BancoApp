import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { Movimiento, MovimientoRequest } from '../models/movimiento.model';

@Injectable({ providedIn: 'root' })
export class MovimientoService {
  private readonly url = `${environment.apiUrl}/movimientos`;

  constructor(private readonly http: HttpClient) {}

  getAll(): Observable<Movimiento[]> {
    return this.http.get<ApiResponse<Movimiento[]>>(this.url)
      .pipe(map(res => res.data));
  }

  create(request: MovimientoRequest): Observable<Movimiento> {
    return this.http.post<ApiResponse<Movimiento>>(this.url, request)
      .pipe(map(res => res.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
