import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../environments/environment';
import type { Producto, ProductoSolicitud } from '../models/producto';

@Injectable({ providedIn: 'root' })
export class ProductoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/producto`;

  listar() {
    return this.http.get<Producto[]>(this.url);
  }

  crear(producto: ProductoSolicitud) {
    return this.http.post<Producto>(this.url, producto);
  }

  actualizar(id: number, producto: ProductoSolicitud) {
    return this.http.put<Producto>(`${this.url}/${id}`, producto);
  }

  eliminar(id: number) {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
