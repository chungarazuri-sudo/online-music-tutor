export type EstadoCurso = 'ACTIVO' | 'INACTIVO' | 'EN_DESARROLLO';
export type EstadoSesion = 'PENDIENTE' | 'EN_PROCESO' | 'COMPLETADA' | 'CANCELADA';

export interface OpcionEstado<T extends string> {
  valor: T;
  etiqueta: string;
  /** Clase de Bootstrap para el badge (text-bg-*). */
  color: string;
}

export const ESTADOS_CURSO: OpcionEstado<EstadoCurso>[] = [
  { valor: 'ACTIVO', etiqueta: 'Activo', color: 'success' },
  { valor: 'EN_DESARROLLO', etiqueta: 'En desarrollo', color: 'warning' },
  { valor: 'INACTIVO', etiqueta: 'Inactivo', color: 'secondary' },
];

export const ESTADOS_SESION: OpcionEstado<EstadoSesion>[] = [
  { valor: 'PENDIENTE', etiqueta: 'Pendiente', color: 'info' },
  { valor: 'EN_PROCESO', etiqueta: 'En proceso', color: 'primary' },
  { valor: 'COMPLETADA', etiqueta: 'Completada', color: 'success' },
  { valor: 'CANCELADA', etiqueta: 'Cancelada', color: 'danger' },
];
