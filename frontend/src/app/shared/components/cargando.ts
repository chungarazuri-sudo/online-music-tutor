import { Component, input } from '@angular/core';

/** Indicador de carga mientras se espera la respuesta del backend. */
@Component({
  selector: 'app-cargando',
  template: `
    <div class="d-flex align-items-center justify-content-center gap-2 py-5 text-body-secondary" role="status">
      <div class="spinner-border spinner-border-sm text-primary"></div>
      <span>{{ texto() }}</span>
    </div>
  `,
})
export class Cargando {
  readonly texto = input('Cargando...');
}
