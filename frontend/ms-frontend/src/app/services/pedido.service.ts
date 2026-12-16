import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../environments/environment';
import type { Pedido, PedidoSolicitud } from '../models/pedido';

@Injectable({ providedIn: 'root' })
export class PedidoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/pedido`;

  listar() {
    return this.http.get<Pedido[]>(this.url);
  }

  crear(solicitud: PedidoSolicitud) {
    return this.http.post<Pedido>(this.url, solicitud);
  }

  actualizar(id: number, solicitud: PedidoSolicitud) {
    return this.http.put<Pedido>(`${this.url}/${id}`, solicitud);
  }

  eliminar(id: number) {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
