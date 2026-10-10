import { HttpClient } from '@angular/common/http';
import { inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

/**
 * Servicio generico reutilizable con las 5 operaciones REST de un recurso.
 * Cada entidad lo extiende indicando su endpoint (ej. 'cursos').
 * `TReq` permite enviar un cuerpo distinto al que se recibe (ej. sesiones).
 */
export abstract class CrudService<T, TReq = T> {
  protected readonly http = inject(HttpClient);
  protected readonly url: string;

  protected constructor(endpoint: string) {
    this.url = `${environment.apiUrl}/${endpoint}`;
  }

  listar(): Observable<T[]> {
    return this.http.get<T[]>(this.url);
  }

  obtener(id: number): Observable<T> {
    return this.http.get<T>(`${this.url}/${id}`);
  }

  crear(entidad: TReq): Observable<T> {
    return this.http.post<T>(this.url, entidad);
  }

  actualizar(id: number, entidad: TReq): Observable<T> {
    return this.http.put<T>(`${this.url}/${id}`, entidad);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
