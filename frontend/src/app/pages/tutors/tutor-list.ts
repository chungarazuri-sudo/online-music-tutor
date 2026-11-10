import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Tutor } from '../../models/tutor';
import { TutorService } from '../../services/tutor.service';
import { ListaBase } from '../../shared/base/lista-base';
import { BotonEliminar } from '../../shared/components/boton-eliminar';
import { Buscador } from '../../shared/components/buscador';
import { Cargando } from '../../shared/components/cargando';
import { EstadoVacio } from '../../shared/components/estado-vacio';
import { OrdenColumna } from '../../shared/components/orden-columna';
import { PageHeader } from '../../shared/components/page-header';
import { Paginador } from '../../shared/components/paginador';

@Component({
  selector: 'app-tutor-list',
  imports: [RouterLink, PageHeader, Buscador, Cargando, EstadoVacio, Paginador, OrdenColumna, BotonEliminar],
  templateUrl: './tutor-list.html',
})
export class TutorList extends ListaBase<Tutor> {
  protected readonly servicio = inject(TutorService);
  protected readonly entidad = 'tutor';
  protected readonly ordenInicial = 'nombre,asc';

  protected describir(t: Tutor): string {
    return `al tutor "${t.nombre}"`;
  }

  protected override advertenciaEliminar(): string {
    return 'También se eliminarán las sesiones que tenga asignadas. ';
  }
}
