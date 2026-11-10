import { Component, computed, input, output } from '@angular/core';

/**
 * Controles de paginacion: resumen "Mostrando X-Y de N", tamano de pagina y botones de pagina.
 * Las paginas llegan en base 0 (como en el backend) y se muestran en base 1.
 */
@Component({
  selector: 'app-paginador',
  template: `
    <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mt-3">
      <div class="d-flex align-items-center gap-2 small text-body-secondary">
        <span>Mostrando {{ desde() }}–{{ hasta() }} de {{ total() }} {{ nombre() }}</span>
        <select
          class="form-select form-select-sm w-auto"
          aria-label="Registros por página"
          [value]="tamano()"
          (change)="cambiarTamano.emit(+$any($event.target).value)"
        >
          @for (t of tamanos(); track t) {
            <option [value]="t">{{ t }} por página</option>
          }
        </select>
      </div>

      @if (totalPaginas() > 1) {
        <nav aria-label="Paginación">
          <ul class="pagination pagination-sm mb-0">
            <li class="page-item" [class.disabled]="pagina() === 0">
              <button type="button" class="page-link" (click)="cambiarPagina.emit(0)" aria-label="Primera página">
                <i class="bi bi-chevron-double-left"></i>
              </button>
            </li>
            <li class="page-item" [class.disabled]="pagina() === 0">
              <button type="button" class="page-link" (click)="cambiarPagina.emit(pagina() - 1)" aria-label="Página anterior">
                <i class="bi bi-chevron-left"></i>
              </button>
            </li>
            @for (p of paginasVisibles(); track p) {
              <li class="page-item" [class.active]="p === pagina()">
                <button
                  type="button"
                  class="page-link"
                  [attr.aria-current]="p === pagina() ? 'page' : null"
                  (click)="cambiarPagina.emit(p)"
                >
                  {{ p + 1 }}
                </button>
              </li>
            }
            <li class="page-item" [class.disabled]="pagina() >= totalPaginas() - 1">
              <button type="button" class="page-link" (click)="cambiarPagina.emit(pagina() + 1)" aria-label="Página siguiente">
                <i class="bi bi-chevron-right"></i>
              </button>
            </li>
            <li class="page-item" [class.disabled]="pagina() >= totalPaginas() - 1">
              <button
                type="button"
                class="page-link"
                (click)="cambiarPagina.emit(totalPaginas() - 1)"
                aria-label="Última página"
              >
                <i class="bi bi-chevron-double-right"></i>
              </button>
            </li>
          </ul>
        </nav>
      }
    </div>
  `,
})
export class Paginador {
  readonly pagina = input.required<number>();
  readonly totalPaginas = input.required<number>();
  readonly total = input.required<number>();
  readonly tamano = input.required<number>();
  /** Cantidad de registros en la pagina actual. */
  readonly cantidad = input.required<number>();
  readonly tamanos = input<number[]>([5, 10, 20, 50]);
  /** Nombre en plural, ej. 'cursos'. */
  readonly nombre = input('registros');

  readonly cambiarPagina = output<number>();
  readonly cambiarTamano = output<number>();

  protected readonly desde = computed(() => (this.total() === 0 ? 0 : this.pagina() * this.tamano() + 1));
  protected readonly hasta = computed(() => this.pagina() * this.tamano() + this.cantidad());

  /** Hasta 5 numeros de pagina alrededor de la actual. */
  protected readonly paginasVisibles = computed(() => {
    const total = this.totalPaginas();
    const inicio = Math.max(0, Math.min(this.pagina() - 2, total - 5));
    const fin = Math.min(total, inicio + 5);
    return Array.from({ length: fin - inicio }, (_, i) => inicio + i);
  });
}
