import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

/** Fecha de hoy en formato yyyy-MM-dd (hora local), el mismo que usa <input type="date">. */
export function hoyIso(): string {
  const d = new Date();
  const mes = String(d.getMonth() + 1).padStart(2, '0');
  const dia = String(d.getDate()).padStart(2, '0');
  return `${d.getFullYear()}-${mes}-${dia}`;
}

/**
 * Como Validators.required pero tambien rechaza textos con solo espacios
 * (equivalente a @NotBlank del backend).
 */
export const requerido: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const valor = control.value;
  if (valor === null || valor === undefined) return { required: true };
  if (typeof valor === 'string' && valor.trim() === '') return { required: true };
  if (Array.isArray(valor) && valor.length === 0) return { required: true };
  return null;
};

/** La fecha no puede ser posterior a hoy (equivalente a @PastOrPresent). */
export const noFutura: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const valor = control.value as string | null;
  return valor && valor > hoyIso() ? { fechaFutura: true } : null;
};

/** El valor debe ser igual al de otro campo del mismo formulario (ej. confirmar contrasena). */
export function igualA(campo: string): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const otro = control.parent?.get(campo);
    if (!otro || !control.value) return null;
    return control.value === otro.value ? null : { noCoincide: true };
  };
}

/** La fecha no puede ser anterior a la de otro campo del mismo formulario. */
export function noAnteriorA(campo: string): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const otra = control.parent?.get(campo)?.value as string | null | undefined;
    const valor = control.value as string | null;
    return valor && otra && valor < otra ? { fechaAnterior: true } : null;
  };
}
