import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: 'categorias',
    title: 'Categorías | Manufactura',
    loadComponent: () => import('./pages/categoria/categoria-page').then((m) => m.CategoriaPage),
  },
  {
    path: 'productos',
    title: 'Productos | Manufactura',
    loadComponent: () => import('./pages/producto/producto-page').then((m) => m.ProductoPage),
  },
  {
    path: 'clientes',
    title: 'Clientes | Manufactura',
    loadComponent: () => import('./pages/cliente/cliente-page').then((m) => m.ClientePage),
  },
  {
    path: 'pedidos',
    title: 'Pedidos | Manufactura',
    loadComponent: () => import('./pages/pedido/pedido-page').then((m) => m.PedidoPage),
  },
  { path: '', pathMatch: 'full', redirectTo: 'categorias' },
  { path: '**', redirectTo: 'categorias' },
];
