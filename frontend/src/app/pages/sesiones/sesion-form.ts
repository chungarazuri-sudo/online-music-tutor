import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Curso } from '../../models/curso';
import { ESTADOS_SESION, EstadoSesion } from '../../models/enums';
import { Instrumento } from '../../models/instrumento';
import { SesionAprendizaje, SesionRequest } from '../../models/sesion';
import { Tutor } from '../../models/tutor';
import { CursoService } from '../../services/curso.service';
import { InstrumentoService } from '../../services/instrumento.service';
import { SesionService } from '../../services/sesion.service';
import { TutorService } from '../../services/tutor.service';
import { FormularioBase } from '../../shared/base/formulario-base';
import { Cargando } from '../../shared/components/cargando';
import { FormField } from '../../shared/components/form-field';
import { PageHeader } from '../../shared/components/page-header';
import { hoyIso, noAnteriorA, noFutura, requerido } from '../../shared/validators/validadores';

/** Una sesion COMPLETADA debe indicar cuando se realizo. */
function requeridaSiCompletada(control: AbstractControl): ValidationErrors | null {
  const estado = control.parent?.get('estado')?.value as EstadoSesion | undefined;
  return estado === 'COMPLETADA' && !control.value ? { requeridaSiCompletada: true } : null;
}

@Component({
  selector: 'app-sesion-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeader, FormField, Cargando],
  templateUrl: './sesion-form.html',
})
export class SesionForm extends FormularioBase<SesionAprendizaje, SesionRequest> {
  protected readonly servicio = inject(SesionService);
  private readonly cursoService = inject(CursoService);
  private readonly tutorService = inject(TutorService);
  private readonly instrumentoService = inject(InstrumentoService);

  protected readonly rutaLista = '/sesiones';
  protected readonly estados = ESTADOS_SESION;
  protected readonly hoy = hoyIso();

  protected readonly cursos = signal<Curso[]>([]);
  protected readonly tutors = signal<Tutor[]>([]);
  protected readonly instrumentos = signal<Instrumento[]>([]);
  protected readonly cargandoCatalogos = signal(true);
  /** Curso de la sesion al editar: se permite conservarlo aunque ahora este INACTIVO. */
  protected readonly cursoOriginal = signal<number | null>(null);

  protected readonly form = inject(NonNullableFormBuilder).group({
    descripcion: ['', [requerido, Validators.minLength(10), Validators.maxLength(500)]],
    fechaProgramada: [hoyIso(), requerido],
    fechaRealizada: ['', [noAnteriorA('fechaProgramada'), noFutura, requeridaSiCompletada]],
    estado: ['PENDIENTE' as EstadoSesion, requerido],
    cursoId: [null as number | null, Validators.required],
    tutorId: [null as number | null, Validators.required],
    instrumentoIds: [[] as number[]],
  });

  constructor() {
    super();
    // fechaRealizada depende de fechaProgramada y del estado: se revalida cuando cambian
    const revalidar = () => this.form.controls.fechaRealizada.updateValueAndValidity();
    this.form.controls.fechaProgramada.valueChanges.pipe(takeUntilDestroyed()).subscribe(revalidar);
    this.form.controls.estado.valueChanges.pipe(takeUntilDestroyed()).subscribe(revalidar);
  }

  /** Primero carga cursos, tutors e instrumentos para los selects; luego la sesion (si es edicion). */
  override ngOnInit(): void {
    forkJoin({
      cursos: this.cursoService.listar(),
      tutors: this.tutorService.listar(),
      instrumentos: this.instrumentoService.listar(),
    }).subscribe({
      next: (r) => {
        this.cursos.set(r.cursos);
        this.tutors.set(r.tutors);
        this.instrumentos.set(r.instrumentos);
        this.cargandoCatalogos.set(false);
        this.cargarRegistro();
      },
      error: () => this.router.navigate([this.rutaLista]),
    });
  }

  protected instrumentoSeleccionado(id: number | undefined): boolean {
    return id !== undefined && this.form.controls.instrumentoIds.value.includes(id);
  }

  protected alternarInstrumento(id: number | undefined): void {
    if (id === undefined) return;
    const control = this.form.controls.instrumentoIds;
    const actuales = control.value;
    control.setValue(actuales.includes(id) ? actuales.filter((x) => x !== id) : [...actuales, id]);
    control.markAsDirty();
  }

  protected llenarFormulario(s: SesionAprendizaje): void {
    this.cursoOriginal.set(s.curso.id ?? null);
    this.form.setValue({
      descripcion: s.descripcion,
      fechaProgramada: s.fechaProgramada,
      fechaRealizada: s.fechaRealizada ?? '',
      estado: s.estado,
      cursoId: s.curso.id ?? null,
      tutorId: s.tutor.id ?? null,
      instrumentoIds: s.instrumentos.map((i) => i.id).filter((id): id is number => id !== undefined),
    });
  }

  protected construirPeticion(): SesionRequest {
    const v = this.form.getRawValue();
    return {
      descripcion: v.descripcion.trim(),
      fechaProgramada: v.fechaProgramada,
      fechaRealizada: v.fechaRealizada || null,
      estado: v.estado,
      curso: { id: v.cursoId! },
      tutor: { id: v.tutorId! },
      instrumentos: v.instrumentoIds.map((id) => ({ id })),
    };
  }

  protected mensajeExito(edicion: boolean): string {
    return edicion ? 'Sesión actualizada correctamente.' : 'Sesión programada correctamente.';
  }
}
