import { HttpClient, HttpParams } from '@angular/common/http';
import { inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ConsultaPagina, Pagina } from '../models/pagina';

/**
 * Servicio generico reutilizable con las operaciones REST de un recurso.
 * Cada entidad lo extiende indicando su endpoint (ej. 'cursos').
 * `TReq` permite enviar un cuerpo distinto al que se recibe (ej. sesiones).
 * Todas las peticiones viajan con el JWT gracias al authInterceptor.
 */
export abstract class CrudService<T, TReq = T> {
  protected readonly http = inject(HttpClient);
  protected readonly url: string;

  protected constructor(endpoint: string) {
    this.url = `${environment.apiUrl}/${endpoint}`;
  }

  /** Lista completa, sin paginar (para listas desplegables). */
  listar(): Observable<T[]> {
    return this.http.get<T[]>(this.url);
  }

  /** Lista paginada: GET /api/{endpoint}/paginado?page=0&size=10&sort=nombre,asc&buscar=... */
  paginar(consulta: ConsultaPagina): Observable<Pagina<T>> {
    let params = new HttpParams();
    for (const [clave, valor] of Object.entries(consulta)) {
      if (valor !== undefined && valor !== '') {
        params = params.set(clave, String(valor));
      }
    }
    return this.http.get<Pagina<T>>(`${this.url}/paginado`, { params });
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
