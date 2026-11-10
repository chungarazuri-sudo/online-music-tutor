import { Component, inject, input, output } from '@angular/core';
import { AuthService } from '../../core/auth.service';

/**
 * Boton de eliminar de las tablas. Solo el rol ADMIN puede eliminar:
 * para USER se muestra deshabilitado con la explicacion (el backend responde 403 de todos modos).
 */
@Component({
  selector: 'app-boton-eliminar',
  template: `
    @if (auth.esAdmin()) {
      <button
        type="button"
        class="btn btn-sm btn-outline-danger"
        title="Eliminar"
        [disabled]="ocupado()"
        (click)="eliminar.emit()"
      >
        <i class="bi bi-trash"></i><span class="visually-hidden">Eliminar</span>
      </button>
    } @else {
      <span class="d-inline-block" tabindex="0" title="Solo un administrador puede eliminar">
        <button type="button" class="btn btn-sm btn-outline-secondary" disabled>
          <i class="bi bi-lock"></i><span class="visually-hidden">Solo un administrador puede eliminar</span>
        </button>
      </span>
    }
  `,
})
export class BotonEliminar {
  protected readonly auth = inject(AuthService);
  readonly ocupado = input(false);
  readonly eliminar = output<void>();
}
