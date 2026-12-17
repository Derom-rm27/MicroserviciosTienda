import { CurrencyPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { finalize } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ProductoService } from '../../services/producto.service';
import { NotificacionService } from '../../services/notificacion.service';
import type { Producto } from '../../models/producto';

type Seccion = 'inventario' | 'caja' | 'compra' | 'venta';

interface Registro {
  referencia?: string;
  productoId?: number;
  producto?: string;
  proveedor?: string;
  concepto?: string;
  cantidad?: number;
  stock?: number;
  importe?: number;
  total?: number;
  tipo?: 'INGRESO' | 'EGRESO';
  estado?: string;
}

const secciones = {
  inventario: { titulo: 'Inventario', descripcion: 'Consulta las existencias y registra ajustes de stock.', accion: 'Registrar ajuste', lista: '/inventario', guardar: '/inventario/movimientos' },
  caja: { titulo: 'Caja', descripcion: 'Revisa el saldo y registra ingresos y egresos.', accion: 'Registrar movimiento', lista: '/caja/movimientos', guardar: '/caja/movimientos' },
  compra: { titulo: 'Compras', descripcion: 'Registra chocolates recibidos de proveedores.', accion: 'Registrar compra', lista: '/compra', guardar: '/compra' },
  venta: { titulo: 'Ventas', descripcion: 'Vende chocolates al precio de Catálogo y descuenta sus existencias.', accion: 'Registrar venta', lista: '/venta', guardar: '/venta' },
} as const;

@Component({
  selector: 'app-operaciones-page',
  imports: [CurrencyPipe, FormsModule],
  templateUrl: './operaciones-page.html',
})
export class OperacionesPage {
  private readonly http = inject(HttpClient);
  private readonly productosApi = inject(ProductoService);
  private readonly avisos = inject(NotificacionService);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly seccion = inject(ActivatedRoute).snapshot.data['seccion'] as Seccion;
  protected readonly config = secciones[this.seccion];
  protected readonly registros = signal<Registro[]>([]);
  protected readonly productos = signal<Producto[]>([]);
  protected readonly saldo = signal<number | null>(null);
  protected readonly cargando = signal(true);
  protected readonly guardando = signal(false);
  protected readonly error = signal(false);
  protected referencia = crypto.randomUUID();
  protected productoId: number | null = null;
  protected cantidad: number | null = 1;
  protected valor: number | null = null;
  protected proveedor = '';
  protected concepto = '';
  protected tipo: 'INGRESO' | 'EGRESO' = 'INGRESO';

  constructor() {
    this.cargar();
    if (this.seccion !== 'caja') {
      this.productosApi.listar().pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe({ next: (productos) => this.productos.set(productos), error: () => {} });
    }
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set(false);
    this.http.get<Registro[]>(environment.apiUrl + this.config.lista)
      .pipe(takeUntilDestroyed(this.destroyRef), finalize(() => this.cargando.set(false)))
      .subscribe({ next: (datos) => this.registros.set(datos), error: () => this.error.set(true) });

    if (this.seccion === 'caja') {
      this.http.get<{ saldo: number }>(environment.apiUrl + '/caja/saldo')
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe({ next: ({ saldo }) => this.saldo.set(saldo), error: () => this.saldo.set(null) });
    }
  }

  protected guardar(): void {
    const { referencia, productoId, cantidad, proveedor, valor, concepto, tipo } = this;
    if (this.guardando()) return;
    if (!/^[A-Za-z0-9_-]{1,64}$/.test(referencia)) {
      this.avisos.error('Usa una referencia de hasta 64 letras, números, guiones o guiones bajos.');
      return;
    }
    if (this.seccion !== 'caja' && (!productoId || cantidad === null || !Number.isInteger(cantidad))) {
      this.avisos.error('Selecciona un producto e ingresa una cantidad entera.');
      return;
    }
    if (this.seccion === 'inventario' && cantidad === 0) {
      this.avisos.error('La cantidad del ajuste debe ser distinta de cero.');
      return;
    }
    if ((this.seccion === 'compra' || this.seccion === 'venta') && (cantidad === null || cantidad < 1)) {
      this.avisos.error('Ingresa una cantidad mayor que cero.');
      return;
    }

    const cuerpos = {
      inventario: {referencia, productoId, delta: cantidad},
      caja: {referencia, tipo, importe: valor, concepto},
      compra: {referencia, productoId, cantidad, costoUnitario: valor, proveedor},
      venta: {referencia, productoId, cantidad},
    };
    this.guardando.set(true);
    this.http.post(environment.apiUrl + this.config.guardar, cuerpos[this.seccion])
      .pipe(takeUntilDestroyed(this.destroyRef), finalize(() => this.guardando.set(false)))
      .subscribe({
        next: () => {
          this.referencia = crypto.randomUUID();
          this.cantidad = 1;
          this.valor = null;
          this.avisos.exito('Operación registrada');
          this.cargar();
        },
        error: () => this.cargar(),
      });
  }

  protected nombre(registro: Registro): string {
    if (registro.producto) return registro.producto;
    if (registro.productoId) {
      return this.productos().find((producto) => producto.id === registro.productoId)?.nombre
        ?? 'Producto #' + registro.productoId;
    }
    return registro.concepto ?? '';
  }
}
