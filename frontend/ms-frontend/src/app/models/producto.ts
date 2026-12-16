import type { Categoria } from './categoria';

export interface ProductoSolicitud {
  nombre: string;
  precio: number;
  categoriaId: number;
}

export interface Producto extends ProductoSolicitud {
  id: number;
  categoria: Categoria | null;
}
