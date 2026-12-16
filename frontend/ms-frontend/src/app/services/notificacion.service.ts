import { Injectable, signal } from '@angular/core';

interface Notificacion {
  tipo: 'exito' | 'error';
  mensaje: string;
}

@Injectable({ providedIn: 'root' })
export class NotificacionService {
  private readonly aviso = signal<Notificacion | null>(null);
  readonly actual = this.aviso.asReadonly();
  private temporizador?: ReturnType<typeof setTimeout>;

  exito(mensaje: string): void {
    this.mostrar({ tipo: 'exito', mensaje });
  }

  error(mensaje: string): void {
    this.mostrar({ tipo: 'error', mensaje });
  }

  cerrar(): void {
    clearTimeout(this.temporizador);
    this.aviso.set(null);
  }

  private mostrar(aviso: Notificacion): void {
    this.cerrar();
    this.aviso.set(aviso);
    this.temporizador = setTimeout(() => this.cerrar(), 4000);
  }
}
