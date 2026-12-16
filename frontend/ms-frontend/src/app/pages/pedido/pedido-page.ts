import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import type { OnInit } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { catchError, finalize, forkJoin, of, type Observable } from 'rxjs';
import type { Cliente } from '../../models/cliente';
import type { EstadoPedido, Pedido, PedidoSolicitud } from '../../models/pedido';
import type { Producto } from '../../models/producto';
import { ClienteService } from '../../services/cliente.service';
import { NotificacionService } from '../../services/notificacion.service';
import { PedidoService } from '../../services/pedido.service';
import { ProductoService } from '../../services/producto.service';
import { ConfirmarEliminacion } from '../../shared/confirmar-eliminacion';

@Component({
  selector: 'app-pedido-page',
  imports: [CurrencyPipe, DatePipe, ReactiveFormsModule, RouterLink, ConfirmarEliminacion],
  templateUrl: './pedido-page.html',
})
export class PedidoPage implements OnInit {
  private readonly api = inject(PedidoService);
  private readonly apiClientes = inject(ClienteService);
  private readonly apiProductos = inject(ProductoService);
  private readonly avisos = inject(NotificacionService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly guardando = signal(false);

  protected readonly pedidos = signal<Pedido[]>([]);
  protected readonly clientes = signal<Cliente[] | null>(null);
  protected readonly productos = signal<Producto[] | null>(null);
  protected readonly estado = signal<'cargando' | 'listo' | 'error'>('cargando');
  protected readonly cargandoOpciones = signal(true);
  protected readonly editando = signal<Pedido | null>(null);
  protected readonly porEliminar = signal<Pedido | null>(null);
  protected readonly ocupado = computed(() => this.estado() === 'cargando' || this.guardando());
  protected readonly estados: Record<EstadoPedido, string> = {
    PENDIENTE: 'Pendiente',
    CONFIRMADO: 'Confirmado',
    ENTREGADO: 'Entregado',
    CANCELADO: 'Cancelado',
  };
  protected readonly opcionesEstado = Object.keys(this.estados) as EstadoPedido[];

  protected readonly formulario = inject(FormBuilder).group({
    clienteId: new FormControl<number | null>(null, Validators.required),
    productoId: new FormControl<number | null>(null, Validators.required),
    cantidad: new FormControl<number | null>(1, [
      Validators.required, Validators.min(1), Validators.max(2147483647), Validators.pattern(/^\d+$/),
    ]),
    estado: new FormControl<EstadoPedido>('PENDIENTE', { nonNullable: true }),
  });
  private readonly productoId = toSignal(this.formulario.controls.productoId.valueChanges, { initialValue: null });
  private readonly cantidad = toSignal(this.formulario.controls.cantidad.valueChanges, { initialValue: 1 });
  protected readonly totalEstimado = computed(() => {
    const actual = this.editando();
    const seleccionado = this.productoId();
    const cantidad = this.cantidad();
    const precio = actual && actual.productoId === seleccionado
      ? actual.precioUnitario
      : this.productos()?.find((producto) => producto.id === seleccionado)?.precio;
    return precio === undefined || cantidad === null || !Number.isInteger(cantidad) || cantidad < 1
      ? null
      : precio * cantidad;
  });

  ngOnInit(): void {
    this.refrescar();
  }

  protected refrescar(): void {
    this.cargarPedidos();
    this.cargandoOpciones.set(true);
    forkJoin({
      clientes: this.apiClientes.listar().pipe(catchError(() => of(null))),
      productos: this.apiProductos.listar().pipe(catchError(() => of(null))),
    }).pipe(takeUntilDestroyed(this.destroyRef), finalize(() => this.cargandoOpciones.set(false)))
      .subscribe(({ clientes, productos }) => {
        this.clientes.set(clientes);
        this.productos.set(productos);
      });
  }

  protected editar(pedido: Pedido): void {
    this.editando.set(pedido);
    this.formulario.reset({
      clienteId: pedido.clienteId, productoId: pedido.productoId, cantidad: pedido.cantidad, estado: pedido.estado,
    });
  }

  protected limpiar(): void {
    this.editando.set(null);
    this.formulario.reset({ cantidad: 1 });
  }

  protected guardar(): void {
    if (this.ocupado() || this.cargandoOpciones()) return;
    const { clienteId, productoId, cantidad, estado } = this.formulario.getRawValue();
    if (this.formulario.invalid || clienteId === null || productoId === null || cantidad === null) {
      this.formulario.markAllAsTouched();
      return;
    }

    const pedido = this.editando();
    const datos: PedidoSolicitud = { clienteId, productoId, cantidad, estado };
    const peticion = pedido ? this.api.actualizar(pedido.id, datos) : this.api.crear(datos);
    this.operar(peticion, pedido ? 'Pedido actualizado' : 'Pedido creado', () => this.limpiar());
  }

  protected eliminar(): void {
    const pedido = this.porEliminar();
    if (!pedido || this.ocupado()) return;
    this.porEliminar.set(null);
    this.operar(this.api.eliminar(pedido.id), 'Pedido eliminado', () => {
      if (this.editando()?.id === pedido.id) this.limpiar();
    });
  }

  private cargarPedidos(): void {
    this.estado.set('cargando');
    this.api.listar().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (pedidos) => {
        this.pedidos.set(pedidos);
        this.estado.set('listo');
      },
      error: () => this.estado.set('error'),
    });
  }

  private operar(peticion: Observable<unknown>, mensaje: string, alTerminar: () => void): void {
    this.guardando.set(true);
    peticion.pipe(takeUntilDestroyed(this.destroyRef), finalize(() => this.guardando.set(false))).subscribe({
      next: () => {
        alTerminar();
        this.cargarPedidos();
        this.avisos.exito(mensaje);
      },
      error: () => undefined,
    });
  }
}
