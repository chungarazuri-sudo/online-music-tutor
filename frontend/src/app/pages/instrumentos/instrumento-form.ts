import { Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Instrumento } from '../../models/instrumento';
import { InstrumentoService } from '../../services/instrumento.service';
import { FormularioBase } from '../../shared/base/formulario-base';
import { Cargando } from '../../shared/components/cargando';
import { FormField } from '../../shared/components/form-field';
import { PageHeader } from '../../shared/components/page-header';
import { requerido } from '../../shared/validators/validadores';

@Component({
  selector: 'app-instrumento-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeader, FormField, Cargando],
  templateUrl: './instrumento-form.html',
})
export class InstrumentoForm extends FormularioBase<Instrumento> {
  protected readonly servicio = inject(InstrumentoService);
  protected readonly rutaLista = '/instrumentos';

  protected readonly form = inject(NonNullableFormBuilder).group({
    codigo: ['', [requerido, Validators.pattern(/^[A-Za-z0-9-]{3,20}$/)]],
    nombre: ['', [requerido, Validators.maxLength(100)]],
    // Backend: stock >= 0 (@PositiveOrZero), precio > 0 (@Positive)
    stock: [0, [requerido, Validators.min(0), Validators.pattern(/^\d+$/)]],
    precio: [0, [requerido, Validators.min(0.01)]],
  });

  protected llenarFormulario(i: Instrumento): void {
    this.form.setValue({ codigo: i.codigo, nombre: i.nombre, stock: i.stock, precio: i.precio });
  }

  protected construirPeticion(): Instrumento {
    const v = this.form.getRawValue();
    return {
      codigo: v.codigo.trim().toUpperCase(),
      nombre: v.nombre.trim(),
      stock: Number(v.stock),
      precio: Number(v.precio),
    };
  }

  protected mensajeExito(edicion: boolean): string {
    return edicion ? 'Instrumento actualizado correctamente.' : 'Instrumento registrado correctamente.';
  }
}
