import { FormControl, FormGroup } from '@angular/forms';
import { mensajeError } from './mensajes-error';
import { hoyIso, igualA, noAnteriorA, noFutura, requerido } from './validadores';

describe('validadores', () => {
  it('requerido rechaza vacios y textos con solo espacios', () => {
    expect(requerido(new FormControl(''))).toEqual({ required: true });
    expect(requerido(new FormControl('   '))).toEqual({ required: true });
    expect(requerido(new FormControl(null))).toEqual({ required: true });
    expect(requerido(new FormControl('Guitarra'))).toBeNull();
    expect(requerido(new FormControl(0))).toBeNull();
  });

  it('noFutura acepta hoy y rechaza manana', () => {
    const manana = new Date();
    manana.setDate(manana.getDate() + 1);
    const mananaIso = `${manana.getFullYear()}-${String(manana.getMonth() + 1).padStart(2, '0')}-${String(manana.getDate()).padStart(2, '0')}`;
    expect(noFutura(new FormControl(hoyIso()))).toBeNull();
    expect(noFutura(new FormControl(mananaIso))).toEqual({ fechaFutura: true });
  });

  it('igualA compara con otro campo del grupo', () => {
    const form = new FormGroup({
      password: new FormControl('secreto1'),
      confirmar: new FormControl('otra', igualA('password')),
    });
    // Al construirse el control aun no tiene padre: se revalida como hace el formulario real
    form.controls.confirmar.updateValueAndValidity();
    expect(form.controls.confirmar.errors).toEqual({ noCoincide: true });
    form.controls.confirmar.setValue('secreto1');
    expect(form.controls.confirmar.errors).toBeNull();
  });

  it('noAnteriorA rechaza fechas anteriores a la de referencia', () => {
    const form = new FormGroup({
      inicio: new FormControl('2026-10-10'),
      fin: new FormControl('2026-10-01', noAnteriorA('inicio')),
    });
    form.controls.fin.updateValueAndValidity();
    expect(form.controls.fin.errors).toEqual({ fechaAnterior: true });
    form.controls.fin.setValue('2026-10-10');
    expect(form.controls.fin.errors).toBeNull();
  });
});

describe('mensajeError', () => {
  it('no muestra errores hasta que el campo se toca', () => {
    const control = new FormControl('', requerido);
    expect(mensajeError(control)).toBeNull();
    control.markAsTouched();
    expect(mensajeError(control)).toBe('Este campo es obligatorio.');
  });

  it('permite personalizar el mensaje', () => {
    const control = new FormControl('12', requerido);
    control.setErrors({ pattern: true });
    control.markAsTouched();
    expect(mensajeError(control, { pattern: 'Debe tener 9 digitos.' })).toBe('Debe tener 9 digitos.');
  });
});
