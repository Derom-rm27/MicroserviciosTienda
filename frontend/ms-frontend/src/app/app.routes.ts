import { Routes } from '@angular/router';

const operaciones = () => import('./pages/chocolates/operaciones-page').then((m) => m.OperacionesPage);

export const routes: Routes = [
  {
    path: 'categorias',
    title: 'Categorías | Tienda de chocolates',
    loadComponent: () => import('./pages/categoria/categoria-page').then((m) => m.CategoriaPage),
  },
  {
    path: 'productos',
    title: 'Productos | Tienda de chocolates',
    loadComponent: () => import('./pages/producto/producto-page').then((m) => m.ProductoPage),
  },
  { path: 'inventario', title: 'Inventario', loadComponent: operaciones, data: { seccion: 'inventario' } },
  { path: 'caja', title: 'Caja', loadComponent: operaciones, data: { seccion: 'caja' } },
  { path: 'compras', title: 'Compras', loadComponent: operaciones, data: { seccion: 'compra' } },
  { path: 'ventas', title: 'Ventas', loadComponent: operaciones, data: { seccion: 'venta' } },
  { path: '', pathMatch: 'full', redirectTo: 'productos' },
  { path: '**', redirectTo: 'productos' },
];
