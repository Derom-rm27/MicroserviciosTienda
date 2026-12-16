import { Component, DestroyRef, ElementRef, computed, inject, signal, viewChild } from '@angular/core';
import type { OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import type { Categoria } from '../../models/categoria';
import { CategoriaService } from '../../services/categoria.service';
import { NotificacionService } from '../../services/notificacion.service';
import { ConfirmarEliminacion } from '../../shared/confirmar-eliminacion';

@Component({
  selector: 'app-categoria-page',
  imports: [ReactiveFormsModule, ConfirmarEliminacion],
  templateUrl: './categoria-page.html',
})
export class CategoriaPage implements OnInit {
  private readonly api = inject(CategoriaService);
  private readonly notificaciones = inject(NotificacionService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly campoNombre = viewChild.required<ElementRef<HTMLInputElement>>('campoNombre');

  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly estado = signal<'cargando' | 'listo' | 'error'>('cargando');
  protected readonly editando = signal<Categoria | null>(null);
  protected readonly porEliminar = signal<Categoria | null>(null);
  private readonly guardando = signal(false);
  protected readonly ocupado = computed(() => this.estado() === 'cargando' || this.guardando());

  protected readonly formulario = inject(FormBuilder).nonNullable.group({
    nombre: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(255)]],
  });

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.estado.set('cargando');
    this.api.listar().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (categorias) => {
        this.categorias.set(categorias);
        this.estado.set('listo');
      },
      error: () => this.estado.set('error'),
    });
  }

  protected editar(categoria: Categoria): void {
    this.editando.set(categoria);
    this.formulario.reset({ nombre: categoria.nombre });
    this.campoNombre().nativeElement.focus();
  }

  protected limpiar(): void {
    this.editando.set(null);
    this.formulario.reset();
  }

  protected guardar(): void {
    if (this.ocupado()) return;
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    const actual = this.editando();
    const solicitud = { nombre: this.formulario.getRawValue().nombre.trim() };
    const peticion = actual ? this.api.actualizar(actual.id, solicitud) : this.api.crear(solicitud);
    this.guardando.set(true);

    peticion.pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.guardando.set(false)),
    ).subscribe({
      next: () => {
        this.limpiar();
        this.cargar();
        this.notificaciones.exito(actual ? 'Categoría actualizada' : 'Categoría creada');
      },
      error: () => undefined,
    });
  }

  protected eliminar(): void {
    const categoria = this.porEliminar();
    if (!categoria || this.ocupado()) return;
    this.porEliminar.set(null);
    this.guardando.set(true);

    this.api.eliminar(categoria.id).pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.guardando.set(false)),
    ).subscribe({
      next: () => {
        if (this.editando()?.id === categoria.id) this.limpiar();
        this.cargar();
        this.notificaciones.exito('Categoría eliminada');
      },
      error: () => undefined,
    });
  }
}
