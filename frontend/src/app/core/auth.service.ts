import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { LoginRequest, LoginResponse, RegistroRequest, Rol } from '../models/auth';
import { NotificationService } from './notification.service';

/** Datos de la sesion que se guardan en el navegador. */
interface Sesion {
  token: string;
  username: string;
  rol: Rol;
  /** Expiracion del token en milisegundos (epoch). */
  expiraEn: number;
}

const CLAVE_SESION = 'strinming.sesion';
/** Claves de la T2 (localStorage) que se eliminan al iniciar. */
const CLAVES_ANTIGUAS = ['strinming.token', 'strinming.username'];

/**
 * Maneja el login, el registro y la sesion del usuario.
 *
 * Almacenamiento del token:
 * - Se guarda en sessionStorage (no en localStorage): se borra al cerrar la pestana
 *   y no se comparte entre pestanas, lo que reduce el tiempo de exposicion del JWT.
 * - Antes de usarlo se valida su expiracion; al vencer se cierra la sesion automaticamente.
 * - Solo se envia al backend propio (ver authInterceptor).
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly notificaciones = inject(NotificationService);
  private readonly url = `${environment.apiUrl}/auth`;

  private readonly sesion = signal<Sesion | null>(cargarSesion());
  private temporizador: ReturnType<typeof setTimeout> | undefined;

  readonly token = computed(() => this.sesion()?.token ?? null);
  readonly username = computed(() => this.sesion()?.username ?? null);
  readonly rol = computed(() => this.sesion()?.rol ?? null);
  readonly autenticado = computed(() => this.sesion() !== null);
  readonly esAdmin = computed(() => this.sesion()?.rol === 'ADMIN');

  constructor() {
    const actual = this.sesion();
    if (actual) {
      this.programarExpiracion(actual.expiraEn);
    }
  }

  /** Comprueba en este instante que haya sesion y que el token no haya vencido. */
  sesionValida(): boolean {
    const actual = this.sesion();
    if (!actual) return false;
    if (actual.expiraEn <= Date.now()) {
      this.limpiar();
      return false;
    }
    return true;
  }

  login(datos: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.url}/login`, datos).pipe(
      tap((res) => {
        const nueva: Sesion = {
          token: res.token,
          username: res.username,
          rol: res.rol,
          expiraEn: res.expiraEn || expiracionDelToken(res.token),
        };
        guardarSesion(nueva);
        this.sesion.set(nueva);
        this.programarExpiracion(nueva.expiraEn);
      }),
    );
  }

  registrar(datos: RegistroRequest): Observable<unknown> {
    return this.http.post(`${this.url}/registro`, datos);
  }

  /** Cierra la sesion. Con `returnUrl` el usuario vuelve a esa pagina despues de iniciar sesion. */
  logout(returnUrl?: string): void {
    this.limpiar();
    const queryParams = returnUrl && returnUrl !== '/login' ? { returnUrl } : undefined;
    this.router.navigate(['/login'], { queryParams });
  }

  /** Cierre por token vencido o rechazado por el backend (401). */
  expirarSesion(): void {
    if (!this.sesion()) return;
    this.notificaciones.aviso('Tu sesión expiró. Vuelve a iniciar sesión.', 'Sesión expirada');
    this.logout(this.router.url);
  }

  private limpiar(): void {
    clearTimeout(this.temporizador);
    borrarSesion();
    this.sesion.set(null);
  }

  private programarExpiracion(expiraEn: number): void {
    clearTimeout(this.temporizador);
    // setTimeout admite como maximo ~24,8 dias
    const restante = Math.min(expiraEn - Date.now(), 2_147_000_000);
    this.temporizador = setTimeout(() => this.expirarSesion(), Math.max(restante, 0));
  }
}

/** Lee el campo `exp` del JWT (segundos). Si no se puede leer se considera vencido. */
export function expiracionDelToken(token: string): number {
  try {
    const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
    return typeof payload.exp === 'number' ? payload.exp * 1000 : 0;
  } catch {
    return 0;
  }
}

function cargarSesion(): Sesion | null {
  try {
    CLAVES_ANTIGUAS.forEach((clave) => localStorage.removeItem(clave));
    const texto = sessionStorage.getItem(CLAVE_SESION);
    if (!texto) return null;
    const sesion = JSON.parse(texto) as Sesion;
    if (!sesion.token || !sesion.username || sesion.expiraEn <= Date.now()) {
      sessionStorage.removeItem(CLAVE_SESION);
      return null;
    }
    return sesion;
  } catch {
    return null;
  }
}

function guardarSesion(sesion: Sesion): void {
  try {
    sessionStorage.setItem(CLAVE_SESION, JSON.stringify(sesion));
  } catch {
    // Sin sessionStorage la sesion solo dura mientras la pagina este abierta
  }
}

function borrarSesion(): void {
  try {
    sessionStorage.removeItem(CLAVE_SESION);
  } catch {
    // nada que borrar
  }
}
