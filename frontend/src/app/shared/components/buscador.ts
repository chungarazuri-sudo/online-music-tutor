import { Component, input, model } from '@angular/core';

/** Caja de busqueda reutilizable con enlace bidireccional: [(texto)]="busqueda". */
@Component({
  selector: 'app-buscador',
  template: `
    <div class="input-group">
      <span class="input-group-text"><i class="bi bi-search"></i></span>
      <input
        type="search"
        class="form-control"
        [placeholder]="placeholder()"
        [attr.aria-label]="placeholder()"
        [value]="texto()"
        (input)="texto.set($any($event.target).value)"
      />
    </div>
  `,
})
export class Buscador {
  readonly texto = model('');
  readonly placeholder = input('Buscar...');
}
