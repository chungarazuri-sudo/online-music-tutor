import { Component, computed, input } from '@angular/core';
import { OpcionEstado } from '../../models/enums';

/** Badge de color para un estado (de curso o de sesion). */
@Component({
  selector: 'app-estado-badge',
  template: `<span class="badge rounded-pill text-bg-{{ opcion()?.color ?? 'secondary' }}">{{ opcion()?.etiqueta ?? valor() }}</span>`,
})
export class EstadoBadge {
  readonly valor = input.required<string>();
  readonly opciones = input.required<OpcionEstado<string>[]>();
  readonly opcion = computed(() => this.opciones().find((o) => o.valor === this.valor()));
}
