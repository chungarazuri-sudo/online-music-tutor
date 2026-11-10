import { Component, computed, input, output } from '@angular/core';

/** Encabezado de columna que ordena la tabla en el backend al hacer clic. */
@Component({
  selector: 'app-orden-columna',
  template: `
    <button
      type="button"
      class="btn btn-link p-0 fw-semibold text-body text-decoration-none text-nowrap"
      [attr.aria-label]="'Ordenar por ' + texto()"
      (click)="ordenar.emit(campo())"
    >
      {{ texto() }}
      <i class="bi ms-1 small" [class]="icono()" [class.opacity-25]="!activa()"></i>
    </button>
  `,
})
export class OrdenColumna {
  /** Campo del backend, ej. 'nombre'. */
  readonly campo = input.required<string>();
  readonly texto = input.required<string>();
  /** Orden actual de la tabla, ej. 'nombre,asc'. */
  readonly orden = input.required<string>();
  readonly ordenar = output<string>();

  protected readonly activa = computed(() => this.orden().split(',')[0] === this.campo());
  protected readonly icono = computed(() =>
    this.activa() && this.orden().endsWith(',desc') ? 'bi-sort-down' : 'bi-sort-up',
  );
}
