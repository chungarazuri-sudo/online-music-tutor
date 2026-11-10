/** Respuesta paginada del backend (PageResponse). */
export interface Pagina<T> {
  content: T[];
  /** Numero de pagina, empieza en 0. */
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  /** Orden aplicado, ej. "nombre,asc". */
  sort: string;
}

/** Parametros que se envian a los endpoints /paginado. */
export interface ConsultaPagina {
  page: number;
  size: number;
  /** Ej. "nombre,asc". */
  sort?: string;
  buscar?: string;
  /** Filtros adicionales, ej. { estado: 'ACTIVO' }. */
  [filtro: string]: string | number | undefined;
}
