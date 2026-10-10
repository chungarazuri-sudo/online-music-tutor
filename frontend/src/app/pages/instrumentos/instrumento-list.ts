import { CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Instrumento } from '../../models/instrumento';
import { InstrumentoService } from '../../services/instrumento.service';
import { ListaBase } from '../../shared/base/lista-base';
import { Buscador } from '../../shared/components/buscador';
import { Cargando } from '../../shared/components/cargando';
import { EstadoVacio } from '../../shared/components/estado-vacio';
import { PageHeader } from '../../shared/components/page-header';

/** Por debajo de este stock se resalta el instrumento. */
const STOCK_BAJO = 5;

@Component({
  selector: 'app-instrumento-list',
  imports: [RouterLink, CurrencyPipe, PageHeader, Buscador, Cargando, EstadoVacio],
  templateUrl: './instrumento-list.html',
})
export class InstrumentoList extends ListaBase<Instrumento> {
  protected readonly servicio = inject(InstrumentoService);
  protected readonly entidad = 'instrumento';
  protected readonly stockBajo = STOCK_BAJO;

  protected textoBusqueda(i: Instrumento): string {
    return `${i.codigo} ${i.nombre}`;
  }

  protected describir(i: Instrumento): string {
    return `el instrumento "${i.nombre}" (${i.codigo})`;
  }

  protected override advertenciaEliminar(): string {
    return 'Si está asignado a alguna sesión no se podrá eliminar. ';
  }
}
