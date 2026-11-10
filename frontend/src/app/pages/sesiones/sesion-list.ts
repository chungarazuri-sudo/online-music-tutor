import { DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ESTADOS_SESION } from '../../models/enums';
import { SesionAprendizaje } from '../../models/sesion';
import { SesionService } from '../../services/sesion.service';
import { ListaBase } from '../../shared/base/lista-base';
import { BotonEliminar } from '../../shared/components/boton-eliminar';
import { Buscador } from '../../shared/components/buscador';
import { Cargando } from '../../shared/components/cargando';
import { EstadoBadge } from '../../shared/components/estado-badge';
import { EstadoVacio } from '../../shared/components/estado-vacio';
import { OrdenColumna } from '../../shared/components/orden-columna';
import { PageHeader } from '../../shared/components/page-header';
import { Paginador } from '../../shared/components/paginador';

@Component({
  selector: 'app-sesion-list',
  imports: [
    RouterLink,
    DatePipe,
    PageHeader,
    Buscador,
    Cargando,
    EstadoVacio,
    EstadoBadge,
    Paginador,
    OrdenColumna,
    BotonEliminar,
  ],
  templateUrl: './sesion-list.html',
})
export class SesionList extends ListaBase<SesionAprendizaje> {
  protected readonly servicio = inject(SesionService);
  protected readonly entidad = 'sesión';
  protected readonly ordenInicial = 'fechaProgramada,desc';
  protected readonly estados = ESTADOS_SESION;

  protected describir(s: SesionAprendizaje): string {
    return `la sesión "${s.descripcion}"`;
  }
}
