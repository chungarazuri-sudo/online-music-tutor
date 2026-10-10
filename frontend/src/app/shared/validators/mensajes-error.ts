import { AbstractControl, ValidationErrors } from '@angular/forms';

export type MensajesPersonalizados = Partial<Record<string, string>>;

const MENSAJES: Record<string, (e: any) => string> = {
  required: () => 'Este campo es obligatorio.',
  email: () => 'Ingresa un correo valido (ej. nombre@dominio.com).',
  minlength: (e) => `Debe tener al menos ${e.requiredLength} caracteres.`,
  maxlength: (e) => `Debe tener como maximo ${e.requiredLength} caracteres.`,
  min: (e) => `El valor minimo es ${e.min}.`,
  max: (e) => `El valor maximo es ${e.max}.`,
  pattern: () => 'El formato no es valido.',
  fechaFutura: () => 'La fecha no puede ser futura.',
  fechaAnterior: () => 'La fecha no puede ser anterior a la fecha programada.',
  noCoincide: () => 'Las contrasenas no coinciden.',
};

/**
 * Devuelve el mensaje del primer error del control, o null si no hay que mostrar nada.
 * Solo muestra errores despues de que el usuario toco el campo o intento guardar.
 */
export function mensajeError(
  control: AbstractControl,
  personalizados: MensajesPersonalizados = {},
): string | null {
  if (!control.invalid || !(control.touched || control.dirty)) return null;
  const errores: ValidationErrors = control.errors ?? {};
  const clave = Object.keys(errores)[0];
  if (!clave) return null;
  return personalizados[clave] ?? MENSAJES[clave]?.(errores[clave]) ?? 'Valor no valido.';
}
