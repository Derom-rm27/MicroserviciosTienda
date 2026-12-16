import { HttpResponse, type HttpInterceptorFn } from '@angular/common/http';
import { tap } from 'rxjs';
import { environment } from '../../environments/environment';

export const headersInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  if (!peticion.url.startsWith(`${environment.apiUrl}/`)) {
    return siguiente(peticion);
  }

  const id = crypto.randomUUID();
  const conCabeceras = peticion.clone({
    setHeaders: {
      'Content-Type': peticion.headers.get('Content-Type') ?? 'application/json',
      'X-Request-Id': id,
      'X-Client': 'ms-frontend',
    },
  });

  return siguiente(conCabeceras).pipe(
    tap((evento) => {
      if (evento instanceof HttpResponse) {
        console.info(
          `[${id}] ${peticion.method} ${peticion.url} → ${evento.status}`,
          `X-Gateway: ${evento.headers.get('X-Gateway')}`,
        );
      }
    }),
  );
};
