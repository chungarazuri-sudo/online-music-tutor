import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { LoginRequest, LoginResponse, RegistroRequest } from '../models/auth';

const TOKEN_KEY = 'strinming.token';
const USER_KEY = 'strinming.username';

/** Maneja el login, el registro y la sesion del usuario (JWT en localStorage). */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly url = `${environment.apiUrl}/auth`;

  private readonly _token = signal<string | null>(leer(TOKEN_KEY));
  private readonly _username = signal<string | null>(leer(USER_KEY));

  readonly token = this._token.asReadonly();
  readonly username = this._username.asReadonly();
  readonly autenticado = computed(() => {
    const token = this._token();
    return token !== null && !tokenExpirado(token);
  });

  login(datos: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.url}/login`, datos).pipe(
      tap((res) => {
        guardar(TOKEN_KEY, res.token);
        guardar(USER_KEY, res.username);
        this._token.set(res.token);
        this._username.set(res.username);
      }),
    );
  }

  registrar(datos: RegistroRequest): Observable<unknown> {
    return this.http.post(`${this.url}/registro`, datos);
  }

  logout(): void {
    borrar(TOKEN_KEY);
    borrar(USER_KEY);
    this._token.set(null);
    this._username.set(null);
    this.router.navigate(['/login']);
  }
}

/** Lee el campo `exp` del JWT; si no se puede leer se considera expirado. */
function tokenExpirado(token: string): boolean {
  try {
    const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
    return typeof payload.exp === 'number' && payload.exp * 1000 < Date.now();
  } catch {
    return true;
  }
}

function leer(clave: string): string | null {
  try {
    return localStorage.getItem(clave);
  } catch {
    return null;
  }
}

function guardar(clave: string, valor: string): void {
  try {
    localStorage.setItem(clave, valor);
  } catch {
    // Sin localStorage la sesion solo dura mientras la pestana este abierta
  }
}

function borrar(clave: string): void {
  try {
    localStorage.removeItem(clave);
  } catch {
    // nada que borrar
  }
}
