import { EstadoCurso } from './enums';

export interface Curso {
  id?: number;
  nombre: string;
  descripcionCorto: string;
  codigoCurso: string;
  /** Formato ISO yyyy-MM-dd */
  fechaCreacion: string;
  estado: EstadoCurso;
}
