import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import type { OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize, type Observable } from 'rxjs';
import type { Cliente } from '../../models/cliente';
import { ClienteService } from '../../services/cliente.service';
import { NotificacionService } from '../../services/notificacion.service';
import { ConfirmarEliminacion } from '../../shared/confirmar-eliminacion';

@Component({
  selector: 'app-cliente-page',
  imports: [ReactiveFormsModule, ConfirmarEliminacion],
  templateUrl: './cliente-page.html',
})
export class ClientePage implements OnInit {
  private readonly api = inject(ClienteService);
  private readonly avisos = inject(NotificacionService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly guardando = signal(false);

  protected readonly clientes = signal<Cliente[]>([]);
  protected readonly estado = signal<'cargando' | 'listo' | 'error'>('cargando');
  protected readonly editando = signal<Cliente | null>(null);
  protected readonly porEliminar = signal<Cliente | null>(null);
  protected readonly ocupado = computed(() => this.estado() === 'cargando' || this.guardando());
  protected readonly campos = [
    { clave: 'dni', nombre: 'DNI', tipo: 'text', limite: 8, error: 'Ingresa los ocho dígitos del DNI.' },
    { clave: 'nombres', nombre: 'Nombres', tipo: 'text', limite: 100, error: 'Ingresa los nombres.' },
    { clave: 'apellidos', nombre: 'Apellidos', tipo: 'text', limite: 100, error: 'Ingresa los apellidos.' },
    { clave: 'telefono', nombre: 'Teléfono', tipo: 'tel', limite: 30, error: 'Revisa el teléfono.' },
    { clave: 'correo', nombre: 'Correo', tipo: 'email', limite: 254, error: 'Revisa la dirección de correo.' },
    { clave: 'direccion', nombre: 'Dirección', tipo: 'text', limite: 255, error: 'Revisa la dirección.' },
  ] as const;
  protected readonly formulario = inject(FormBuilder).nonNullable.group({
    dni: ['', [Validators.required, Validators.pattern(/^[0-9]{8}$/)]],
    nombres: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
    apellidos: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
    telefono: ['', Validators.maxLength(30)],
    correo: ['', [Validators.email, Validators.maxLength(254)]],
    direccion: ['', Validators.maxLength(255)],
  });

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.estado.set('cargando');
    this.api.listar().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (clientes) => {
        this.clientes.set(clientes);
        this.estado.set('listo');
      },
      error: () => this.estado.set('error'),
    });
  }

  protected editar(cliente: Cliente): void {
    this.editando.set(cliente);
    this.formulario.reset({
      dni: cliente.dni, nombres: cliente.nombres, apellidos: cliente.apellidos,
      telefono: cliente.telefono ?? '', correo: cliente.correo ?? '', direccion: cliente.direccion ?? '',
    });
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
    const cliente = this.editando();
    const datos = this.formulario.getRawValue();
    const peticion = cliente ? this.api.actualizar(cliente.id, datos) : this.api.crear(datos);
    this.operar(peticion, cliente ? 'Cliente actualizado' : 'Cliente creado', () => this.limpiar());
  }

  protected eliminar(): void {
    const cliente = this.porEliminar();
    if (!cliente || this.ocupado()) return;
    this.porEliminar.set(null);
    this.operar(this.api.eliminar(cliente.id), 'Cliente eliminado', () => {
      if (this.editando()?.id === cliente.id) this.limpiar();
    });
  }

  private operar(peticion: Observable<unknown>, mensaje: string, alTerminar: () => void): void {
    this.guardando.set(true);
    peticion.pipe(takeUntilDestroyed(this.destroyRef), finalize(() => this.guardando.set(false))).subscribe({
      next: () => {
        alTerminar();
        this.cargar();
        this.avisos.exito(mensaje);
      },
      error: () => undefined,
    });
  }
}
