import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../core/auth.service';
import { ESTADOS_SESION } from '../../models/enums';
import { SesionAprendizaje } from '../../models/sesion';
import { CursoService } from '../../services/curso.service';
import { InstrumentoService } from '../../services/instrumento.service';
import { SesionService } from '../../services/sesion.service';
import { TutorService } from '../../services/tutor.service';
import { Cargando } from '../../shared/components/cargando';
import { EstadoBadge } from '../../shared/components/estado-badge';
import { EstadoVacio } from '../../shared/components/estado-vacio';
import { PageHeader } from '../../shared/components/page-header';
import { hoyIso } from '../../shared/validators/validadores';

interface Resumen {
  cursos: number;
  tutors: number;
  instrumentos: number;
  sesiones: number;
}

/** Panel de inicio: totales por modulo, accesos rapidos y proximas sesiones. */
@Component({
  selector: 'app-inicio',
  imports: [RouterLink, DatePipe, PageHeader, Cargando, EstadoBadge, EstadoVacio],
  templateUrl: './inicio.html',
})
export class Inicio implements OnInit {
  private readonly cursoService = inject(CursoService);
  private readonly tutorService = inject(TutorService);
  private readonly instrumentoService = inject(InstrumentoService);
  private readonly sesionService = inject(SesionService);
  protected readonly auth = inject(AuthService);

  protected readonly estadosSesion = ESTADOS_SESION;
  protected readonly cargando = signal(true);
  protected readonly resumen = signal<Resumen | null>(null);
  private readonly sesiones = signal<SesionAprendizaje[]>([]);

  /** Sesiones pendientes o en proceso desde hoy, ordenadas por fecha (maximo 5). */
  protected readonly proximas = computed(() => {
    const hoy = hoyIso();
    return this.sesiones()
      .filter((s) => (s.estado === 'PENDIENTE' || s.estado === 'EN_PROCESO') && s.fechaProgramada >= hoy)
      .sort((a, b) => a.fechaProgramada.localeCompare(b.fechaProgramada))
      .slice(0, 5);
  });

  protected readonly modulos = [
    { clave: 'cursos', titulo: 'Cursos', icono: 'journal-bookmark', ruta: '/cursos', color: 'primary' },
    { clave: 'tutors', titulo: 'Tutors', icono: 'person-video3', ruta: '/tutors', color: 'success' },
    { clave: 'instrumentos', titulo: 'Instrumentos', icono: 'boombox', ruta: '/instrumentos', color: 'warning' },
    { clave: 'sesiones', titulo: 'Sesiones', icono: 'calendar-event', ruta: '/sesiones', color: 'info' },
  ] as const;

  ngOnInit(): void {
    forkJoin({
      cursos: this.cursoService.listar(),
      tutors: this.tutorService.listar(),
      instrumentos: this.instrumentoService.listar(),
      sesiones: this.sesionService.listar(),
    }).subscribe({
      next: (r) => {
        this.resumen.set({
          cursos: r.cursos.length,
          tutors: r.tutors.length,
          instrumentos: r.instrumentos.length,
          sesiones: r.sesiones.length,
        });
        this.sesiones.set(r.sesiones);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false),
    });
  }
}
