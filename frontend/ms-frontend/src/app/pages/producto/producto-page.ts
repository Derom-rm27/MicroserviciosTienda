import { CurrencyPipe } from '@angular/common';
import { Component, DestroyRef, ElementRef, computed, inject, signal, viewChild } from '@angular/core';
import type { OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import type { Categoria } from '../../models/categoria';
import type { Producto } from '../../models/producto';
import { CategoriaService } from '../../services/categoria.service';
import { NotificacionService } from '../../services/notificacion.service';
import { ProductoService } from '../../services/producto.service';
import { ConfirmarEliminacion } from '../../shared/confirmar-eliminacion';

@Component({
  selector: 'app-producto-page',
  imports: [CurrencyPipe, ReactiveFormsModule, RouterLink, ConfirmarEliminacion],
  templateUrl: './producto-page.html',
})
export class ProductoPage implements OnInit {
  private readonly api = inject(ProductoService);
  private readonly apiCategorias = inject(CategoriaService);
  private readonly notificaciones = inject(NotificacionService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly campoNombre = viewChild.required<ElementRef<HTMLInputElement>>('campoNombre');

  protected readonly productos = signal<Producto[]>([]);
  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly estado = signal<'cargando' | 'listo' | 'error'>('cargando');
  protected readonly estadoCategorias = signal<'cargando' | 'listo' | 'error'>('cargando');
  protected readonly editando = signal<Producto | null>(null);
  protected readonly porEliminar = signal<Producto | null>(null);
  private readonly guardando = signal(false);
  protected readonly ocupado = computed(() => this.estado() === 'cargando' || this.guardando());
  protected readonly categoriaFueraDeLista = computed(() => {
    const categoriaId = this.editando()?.categoriaId;
    return categoriaId !== undefined && !this.categorias().some(({ id }) => id === categoriaId)
      ? categoriaId
      : null;
  });

  protected readonly formulario = inject(FormBuilder).group({
    nombre: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/\S/), Validators.maxLength(255)],
    }),
    precio: new FormControl<number | null>(null, [
      Validators.required,
      Validators.pattern(/^\d{1,12}(\.\d{1,2})?$/),
    ]),
    categoriaId: new FormControl<number | null>(null, Validators.required),
  });

  ngOnInit(): void {
    this.refrescar();
  }

  protected refrescar(): void {
    this.cargarProductos();
    this.estadoCategorias.set('cargando');
    this.apiCategorias.listar().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (categorias) => {
        this.categorias.set(categorias);
        this.estadoCategorias.set('listo');
      },
      error: () => this.estadoCategorias.set('error'),
    });
  }

  protected editar(producto: Producto): void {
    this.editando.set(producto);
    this.formulario.reset({
      nombre: producto.nombre,
      precio: producto.precio,
      categoriaId: producto.categoriaId,
    });
    this.campoNombre().nativeElement.focus();
  }

  protected limpiar(): void {
    this.editando.set(null);
    this.formulario.reset();
  }

  protected guardar(): void {
    if (this.ocupado()) return;
    const { nombre, precio, categoriaId } = this.formulario.getRawValue();
    if (this.formulario.invalid || precio === null || categoriaId === null) {
      this.formulario.markAllAsTouched();
      return;
    }

    const actual = this.editando();
    const solicitud = { nombre: nombre.trim(), precio, categoriaId };
    const peticion = actual ? this.api.actualizar(actual.id, solicitud) : this.api.crear(solicitud);
    this.guardando.set(true);

    peticion.pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.guardando.set(false)),
    ).subscribe({
      next: () => {
        this.limpiar();
        this.cargarProductos();
        this.notificaciones.exito(actual ? 'Producto actualizado' : 'Producto creado');
      },
      error: () => undefined,
    });
  }

  protected eliminar(): void {
    const producto = this.porEliminar();
    if (!producto || this.ocupado()) return;
    this.porEliminar.set(null);
    this.guardando.set(true);

    this.api.eliminar(producto.id).pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.guardando.set(false)),
    ).subscribe({
      next: () => {
        if (this.editando()?.id === producto.id) this.limpiar();
        this.cargarProductos();
        this.notificaciones.exito('Producto eliminado');
      },
      error: () => undefined,
    });
  }

  private cargarProductos(): void {
    this.estado.set('cargando');
    this.api.listar().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (productos) => {
        this.productos.set(productos);
        this.estado.set('listo');
      },
      error: () => this.estado.set('error'),
    });
  }
}
