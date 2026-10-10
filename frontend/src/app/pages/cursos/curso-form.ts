import { Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Curso } from '../../models/curso';
import { ESTADOS_CURSO, EstadoCurso } from '../../models/enums';
import { CursoService } from '../../services/curso.service';
import { FormularioBase } from '../../shared/base/formulario-base';
import { Cargando } from '../../shared/components/cargando';
import { FormField } from '../../shared/components/form-field';
import { PageHeader } from '../../shared/components/page-header';
import { hoyIso, noFutura, requerido } from '../../shared/validators/validadores';

@Component({
  selector: 'app-curso-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeader, FormField, Cargando],
  templateUrl: './curso-form.html',
})
export class CursoForm extends FormularioBase<Curso> {
  protected readonly servicio = inject(CursoService);
  protected readonly rutaLista = '/cursos';
  protected readonly estados = ESTADOS_CURSO;
  protected readonly hoy = hoyIso();

  protected readonly form = inject(NonNullableFormBuilder).group({
    nombre: ['', [requerido, Validators.maxLength(100)]],
    descripcionCorto: ['', [requerido, Validators.maxLength(150)]],
    codigoCurso: ['', [requerido, Validators.pattern(/^[A-Za-z0-9-]{3,20}$/)]],
    fechaCreacion: [hoyIso(), [requerido, noFutura]],
    estado: ['ACTIVO' as EstadoCurso, requerido],
  });

  protected llenarFormulario(c: Curso): void {
    this.form.setValue({
      nombre: c.nombre,
      descripcionCorto: c.descripcionCorto,
      codigoCurso: c.codigoCurso,
      fechaCreacion: c.fechaCreacion,
      estado: c.estado,
    });
  }

  protected construirPeticion(): Curso {
    const v = this.form.getRawValue();
    return {
      ...v,
      nombre: v.nombre.trim(),
      descripcionCorto: v.descripcionCorto.trim(),
      codigoCurso: v.codigoCurso.trim().toUpperCase(),
    };
  }

  protected mensajeExito(edicion: boolean): string {
    return edicion ? 'Curso actualizado correctamente.' : 'Curso registrado correctamente.';
  }
}
