import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Tutor } from '../../models/tutor';
import { TutorService } from '../../services/tutor.service';
import { ListaBase } from '../../shared/base/lista-base';
import { Buscador } from '../../shared/components/buscador';
import { Cargando } from '../../shared/components/cargando';
import { EstadoVacio } from '../../shared/components/estado-vacio';
import { PageHeader } from '../../shared/components/page-header';

@Component({
  selector: 'app-tutor-list',
  imports: [RouterLink, PageHeader, Buscador, Cargando, EstadoVacio],
  templateUrl: './tutor-list.html',
})
export class TutorList extends ListaBase<Tutor> {
  protected readonly servicio = inject(TutorService);
  protected readonly entidad = 'tutor';

  protected textoBusqueda(t: Tutor): string {
    return `${t.nombre} ${t.especialidad} ${t.email ?? ''} ${t.telefono}`;
  }

  protected describir(t: Tutor): string {
    return `al tutor "${t.nombre}"`;
  }

  protected override advertenciaEliminar(): string {
    return 'También se eliminarán las sesiones que tenga asignadas. ';
  }
}
