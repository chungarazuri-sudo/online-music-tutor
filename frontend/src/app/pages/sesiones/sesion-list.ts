import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ESTADOS_SESION, EstadoSesion } from '../../models/enums';
import { SesionAprendizaje } from '../../models/sesion';
import { SesionService } from '../../services/sesion.service';
import { ListaBase } from '../../shared/base/lista-base';
import { Buscador } from '../../shared/components/buscador';
import { Cargando } from '../../shared/components/cargando';
import { EstadoBadge } from '../../shared/components/estado-badge';
import { EstadoVacio } from '../../shared/components/estado-vacio';
import { PageHeader } from '../../shared/components/page-header';

@Component({
  selector: 'app-sesion-list',
  imports: [RouterLink, DatePipe, PageHeader, Buscador, Cargando, EstadoVacio, EstadoBadge],
  templateUrl: './sesion-list.html',
})
export class SesionList extends ListaBase<SesionAprendizaje> {
  protected readonly servicio = inject(SesionService);
  protected readonly entidad = 'sesión';
  protected readonly estados = ESTADOS_SESION;
  protected readonly filtroEstado = signal<EstadoSesion | ''>('');

  protected textoBusqueda(s: SesionAprendizaje): string {
    const instrumentos = s.instrumentos.map((i) => i.nombre).join(' ');
    return `${s.descripcion} ${s.curso.nombre} ${s.curso.codigoCurso} ${s.tutor.nombre} ${instrumentos}`;
  }

  protected describir(s: SesionAprendizaje): string {
    return `la sesión "${s.descripcion}"`;
  }

  protected override filtroExtra(s: SesionAprendizaje): boolean {
    return !this.filtroEstado() || s.estado === this.filtroEstado();
  }
}
