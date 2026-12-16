import type { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { defer, finalize } from 'rxjs';
import { LoadingService } from '../services/loading.service';

export const loadingInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  const carga = inject(LoadingService);

  return defer(() => {
    carga.iniciar();
    return siguiente(peticion);
  }).pipe(finalize(() => carga.terminar()));
};
