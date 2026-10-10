import { Component, computed, effect, input, signal } from '@angular/core';
import { AbstractControl } from '@angular/forms';
import { MensajesPersonalizados, mensajeError } from '../validators/mensajes-error';

/**
 * Envuelve un campo de formulario: etiqueta + input proyectado + mensaje de error.
 * Escucha los eventos del control para refrescar el error (compatible con OnPush/zoneless).
 *
 * <app-form-field label="Nombre" for="nombre" [control]="form.controls.nombre">
 *   <input id="nombre" class="form-control" formControlName="nombre">
 * </app-form-field>
 */
@Component({
  selector: 'app-form-field',
  template: `
    <div class="mb-3">
      <label class="form-label fw-semibold" [attr.for]="for()">
        {{ label() }}
        @if (obligatorio()) {
          <span class="text-danger" aria-hidden="true">*</span>
        }
      </label>
      <ng-content />
      @if (error(); as e) {
        <div class="invalid-feedback d-block" role="alert">
          <i class="bi bi-exclamation-circle me-1"></i>{{ e }}
        </div>
      } @else if (ayuda()) {
        <div class="form-text">{{ ayuda() }}</div>
      }
    </div>
  `,
})
export class FormField {
  readonly label = input.required<string>();
  readonly for = input<string>();
  readonly control = input.required<AbstractControl>();
  readonly obligatorio = input(false);
  readonly ayuda = input<string>();
  readonly mensajes = input<MensajesPersonalizados>({});

  /** Se incrementa con cada cambio de valor, estado o "touched" del control. */
  private readonly version = signal(0);

  readonly error = computed(() => {
    this.version();
    return mensajeError(this.control(), this.mensajes());
  });

  constructor() {
    effect((onCleanup) => {
      const sub = this.control().events.subscribe(() => this.version.update((v) => v + 1));
      onCleanup(() => sub.unsubscribe());
    });
  }
}
