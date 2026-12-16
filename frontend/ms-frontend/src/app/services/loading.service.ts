import { Injectable, computed, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class LoadingService {
  private readonly pendientes = signal(0);
  readonly cargando = computed(() => this.pendientes() > 0);

  iniciar(): void {
    this.pendientes.update((cantidad) => cantidad + 1);
  }

  terminar(): void {
    this.pendientes.update((cantidad) => cantidad - 1);
  }
}
