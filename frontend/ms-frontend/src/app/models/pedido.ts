export type EstadoPedido = 'PENDIENTE' | 'CONFIRMADO' | 'ENTREGADO' | 'CANCELADO';

export interface PedidoSolicitud {
  clienteId: number;
  productoId: number;
  cantidad: number;
  estado: EstadoPedido;
}

export interface Pedido extends PedidoSolicitud {
  id: number;
  fecha: string;
  precioUnitario: number;
  total: number;
  cliente: { id: number; nombres: string; apellidos: string } | null;
  producto: { id: number; nombre: string; precio: number } | null;
}
