import { Injectable } from '@angular/core';
import {
  HttpRequest, HttpHandler, HttpEvent,
  HttpInterceptor, HttpErrorResponse
} from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { NotificationService } from '../../shared/components/notification/notification.service';

@Injectable()
export class ErrorInterceptor implements HttpInterceptor {

  constructor(private readonly notificationService: NotificationService) {}

  intercept(req: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    return next.handle(req).pipe(
      catchError((error: HttpErrorResponse) => {
        let message = 'Error inesperado';

        if (error.error?.message) {
          message = error.error.message;
        } else if (error.error?.data && typeof error.error.data === 'object') {
          message = Object.values(error.error.data).join(', ');
        } else if (error.status === 0) {
          message = 'No se puede conectar al servidor';
        }

        this.notificationService.error(message);
        return throwError(() => ({ status: error.status, message }));
      })
    );
  }
}
