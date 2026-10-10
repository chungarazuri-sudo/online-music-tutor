import { Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Tutor } from '../../models/tutor';
import { TutorService } from '../../services/tutor.service';
import { FormularioBase } from '../../shared/base/formulario-base';
import { Cargando } from '../../shared/components/cargando';
import { FormField } from '../../shared/components/form-field';
import { PageHeader } from '../../shared/components/page-header';
import { requerido } from '../../shared/validators/validadores';

@Component({
  selector: 'app-tutor-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeader, FormField, Cargando],
  templateUrl: './tutor-form.html',
})
export class TutorForm extends FormularioBase<Tutor> {
  protected readonly servicio = inject(TutorService);
  protected readonly rutaLista = '/tutors';

  protected readonly form = inject(NonNullableFormBuilder).group({
    nombre: ['', [requerido, Validators.maxLength(100)]],
    especialidad: ['', [requerido, Validators.maxLength(100)]],
    // Mismo patron que el backend: exactamente 9 digitos
    telefono: ['', [requerido, Validators.pattern(/^[0-9]{9}$/)]],
    email: ['', Validators.email],
  });

  protected llenarFormulario(t: Tutor): void {
    this.form.setValue({
      nombre: t.nombre,
      especialidad: t.especialidad,
      telefono: t.telefono,
      email: t.email ?? '',
    });
  }

  protected construirPeticion(): Tutor {
    const v = this.form.getRawValue();
    return {
      nombre: v.nombre.trim(),
      especialidad: v.especialidad.trim(),
      telefono: v.telefono.trim(),
      email: v.email.trim() || null,
    };
  }

  protected mensajeExito(edicion: boolean): string {
    return edicion ? 'Tutor actualizado correctamente.' : 'Tutor registrado correctamente.';
  }
}
