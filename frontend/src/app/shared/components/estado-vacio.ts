import { Component, input } from '@angular/core';

/** Mensaje cuando una lista no tiene registros (o la busqueda no encontro nada). */
@Component({
  selector: 'app-estado-vacio',
  template: `
    <div class="text-center py-5 text-body-secondary">
      <i class="bi bi-{{ icono() }} display-5 d-block mb-3 opacity-50"></i>
      <p class="mb-3">{{ mensaje() }}</p>
      <ng-content />
    </div>
  `,
})
export class EstadoVacio {
  readonly mensaje = input.required<string>();
  readonly icono = input('inbox');
}
