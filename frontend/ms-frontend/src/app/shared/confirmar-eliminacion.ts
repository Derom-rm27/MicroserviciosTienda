import { Component, ElementRef, input, output, viewChild } from '@angular/core';
import type { AfterViewInit } from '@angular/core';

@Component({
  selector: 'app-confirmar-eliminacion',
  template: `
    <dialog #dialogo aria-labelledby="titulo-eliminar" (cancel)="cancelar.emit()">
      <h2 id="titulo-eliminar">¿Eliminar «{{ nombre() }}»?</h2>
      <p>El registro se quitará de la lista.</p>
      <div class="dialog-actions">
        <button type="button" class="button button-secondary" autofocus (click)="cancelar.emit()">
          Cancelar
        </button>
        <button type="button" class="button button-danger" (click)="confirmar.emit()">
          Eliminar
        </button>
      </div>
    </dialog>
  `,
})
export class ConfirmarEliminacion implements AfterViewInit {
  readonly nombre = input.required<string>();
  readonly confirmar = output<void>();
  readonly cancelar = output<void>();
  private readonly dialogo = viewChild.required<ElementRef<HTMLDialogElement>>('dialogo');

  ngAfterViewInit(): void {
    this.dialogo().nativeElement.showModal();
  }
}
