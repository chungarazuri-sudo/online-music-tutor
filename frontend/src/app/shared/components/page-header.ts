import { Component, input } from '@angular/core';

/** Encabezado comun de las pantallas: icono, titulo, subtitulo y botones de accion. */
@Component({
  selector: 'app-page-header',
  template: `
    <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
      <div>
        <h1 class="page-title d-flex align-items-center gap-2">
          @if (icono()) {
            <i class="bi bi-{{ icono() }} text-primary"></i>
          }
          {{ titulo() }}
        </h1>
        @if (subtitulo()) {
          <p class="page-subtitle mb-0" [class.ms-4]="!!icono()" [class.ps-2]="!!icono()">{{ subtitulo() }}</p>
        }
      </div>
      <div class="d-flex gap-2">
        <ng-content />
      </div>
    </div>
  `,
})
export class PageHeader {
  readonly titulo = input.required<string>();
  readonly subtitulo = input<string>();
  readonly icono = input<string>();
}
