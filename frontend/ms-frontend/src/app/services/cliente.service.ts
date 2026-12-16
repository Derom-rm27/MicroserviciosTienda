import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../environments/environment';
import type { Cliente, ClienteSolicitud } from '../models/cliente';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/cliente`;

  listar() {
    return this.http.get<Cliente[]>(this.url);
  }

  crear(solicitud: ClienteSolicitud) {
    return this.http.post<Cliente>(this.url, solicitud);
  }

  actualizar(id: number, solicitud: ClienteSolicitud) {
    return this.http.put<Cliente>(`${this.url}/${id}`, solicitud);
  }

  eliminar(id: number) {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
