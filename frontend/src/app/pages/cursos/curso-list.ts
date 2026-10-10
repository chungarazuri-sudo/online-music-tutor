import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Curso } from '../../models/curso';
import { ESTADOS_CURSO, EstadoCurso } from '../../models/enums';
import { CursoService } from '../../services/curso.service';
import { ListaBase } from '../../shared/base/lista-base';
import { Buscador } from '../../shared/components/buscador';
import { Cargando } from '../../shared/components/cargando';
import { EstadoBadge } from '../../shared/components/estado-badge';
import { EstadoVacio } from '../../shared/components/estado-vacio';
import { PageHeader } from '../../shared/components/page-header';

@Component({
  selector: 'app-curso-list',
  imports: [RouterLink, DatePipe, PageHeader, Buscador, Cargando, EstadoVacio, EstadoBadge],
  templateUrl: './curso-list.html',
})
export class CursoList extends ListaBase<Curso> {
  protected readonly servicio = inject(CursoService);
  protected readonly entidad = 'curso';
  protected readonly estados = ESTADOS_CURSO;
  protected readonly filtroEstado = signal<EstadoCurso | ''>('');

  protected textoBusqueda(c: Curso): string {
    return `${c.codigoCurso} ${c.nombre} ${c.descripcionCorto}`;
  }

  protected describir(c: Curso): string {
    return `el curso "${c.nombre}" (${c.codigoCurso})`;
  }

  protected override advertenciaEliminar(): string {
    return 'También se eliminarán todas sus sesiones de aprendizaje. ';
  }

  protected override filtroExtra(c: Curso): boolean {
    return !this.filtroEstado() || c.estado === this.filtroEstado();
  }
}
