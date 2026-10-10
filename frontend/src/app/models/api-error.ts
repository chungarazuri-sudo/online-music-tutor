/** Formato de error que devuelve el GlobalExceptionHandler del backend. */
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  details: string[] | null;
}
