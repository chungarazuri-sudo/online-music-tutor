import { DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Curso } from '../../models/curso';
import { ESTADOS_CURSO } from '../../models/enums';
import { CursoService } from '../../services/curso.service';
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
  selector: 'app-curso-list',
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
  templateUrl: './curso-list.html',
})
export class CursoList extends ListaBase<Curso> {
  protected readonly servicio = inject(CursoService);
  protected readonly entidad = 'curso';
  protected readonly ordenInicial = 'nombre,asc';
  protected readonly estados = ESTADOS_CURSO;

  protected describir(c: Curso): string {
    return `el curso "${c.nombre}" (${c.codigoCurso})`;
  }

  protected override advertenciaEliminar(): string {
    return 'También se eliminarán todas sus sesiones de aprendizaje. ';
  }
}
