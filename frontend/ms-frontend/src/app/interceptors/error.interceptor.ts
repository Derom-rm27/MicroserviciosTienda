import { HttpErrorResponse, type HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { NotificacionService } from '../services/notificacion.service';

export const errorInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  const notificaciones = inject(NotificacionService);

  return siguiente(peticion).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        notificaciones.error(mensajeHttp(error.status));
        console.error(`${peticion.method} ${peticion.url} → ${error.status}`);
      }
      return throwError(() => error);
    }),
  );
};

function mensajeHttp(estado: number): string {
  switch (estado) {
    case 0:
      return 'Sin conexión con el Gateway o bloqueado por CORS';
    case 400:
      return 'Datos inválidos';
    case 404:
      return 'Registro no encontrado';
    case 409:
      return 'La operación entra en conflicto. Revisa la referencia o las existencias';
    case 503:
      return 'Servicio no disponible, intente en unos segundos';
    default:
      return estado >= 500 ? 'Error en el servidor' : `Error ${estado}`;
  }
}
