import { Curso } from './curso';
import { EstadoSesion } from './enums';
import { Instrumento } from './instrumento';
import { Tutor } from './tutor';

/** Sesion tal como la devuelve el backend (con las relaciones completas). */
export interface SesionAprendizaje {
  id?: number;
  descripcion: string;
  /** Formato ISO yyyy-MM-dd */
  fechaProgramada: string;
  fechaRealizada?: string | null;
  estado: EstadoSesion;
  curso: Curso;
  tutor: Tutor;
  instrumentos: Instrumento[];
}

/** Cuerpo que se envia al crear o actualizar: las relaciones van solo por id. */
export interface SesionRequest {
  descripcion: string;
  fechaProgramada: string;
  fechaRealizada: string | null;
  estado: EstadoSesion;
  curso: { id: number };
  tutor: { id: number };
  instrumentos: { id: number }[];
}
