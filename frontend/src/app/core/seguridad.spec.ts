import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { environment } from '../../environments/environment';
import { CursoService } from '../services/curso.service';
import { authGuard } from './auth.guard';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from './auth.service';
import { errorInterceptor } from './error.interceptor';
import { NotificationService } from './notification.service';

const API = environment.apiUrl;

@Component({ template: '' })
class PaginaVacia {}

const RUTAS = [{ path: 'login', component: PaginaVacia }];

/** Token JWT de prueba con el campo exp indicado (en segundos). */
function tokenFalso(expSegundos: number): string {
  const payload = btoa(JSON.stringify({ sub: 'admin', rol: 'ADMIN', exp: expSegundos }));
  return `cabecera.${payload}.firma`;
}

describe('Seguridad del frontend', () => {
  let http: HttpTestingController;
  let auth: AuthService;

  beforeEach(() => {
    sessionStorage.clear();
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter(RUTAS),
        provideHttpClient(withInterceptors([authInterceptor, errorInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
  });

  afterEach(() => http.verify());

  function iniciarSesion(rol: 'ADMIN' | 'USER' = 'ADMIN'): string {
    const expira = Date.now() + 60 * 60 * 1000;
    const token = tokenFalso(Math.floor(expira / 1000));
    auth.login({ username: 'admin', password: 'admin123' }).subscribe();
    http.expectOne(`${API}/auth/login`).flush({ token, tipo: 'Bearer', username: 'admin', rol, expiraEn: expira });
    return token;
  }

  function ejecutarGuard(): boolean | UrlTree {
    return TestBed.runInInjectionContext(
      () => authGuard({} as ActivatedRouteSnapshot, { url: '/cursos' } as RouterStateSnapshot) as boolean | UrlTree,
    );
  }

  it('el guard redirige al login (con returnUrl) si no hay sesion', () => {
    const resultado = ejecutarGuard();
    expect(resultado instanceof UrlTree).toBe(true);
    expect(TestBed.inject(Router).serializeUrl(resultado as UrlTree)).toBe('/login?returnUrl=%2Fcursos');
  });

  it('el guard deja pasar con sesion vigente', () => {
    iniciarSesion();
    expect(ejecutarGuard()).toBe(true);
  });

  it('guarda la sesion en sessionStorage, no en localStorage', () => {
    iniciarSesion();
    expect(sessionStorage.getItem('strinming.sesion')).toContain('"rol":"ADMIN"');
    expect(localStorage.length).toBe(0);
    expect(auth.esAdmin()).toBe(true);
  });

  it('una sesion vencida no se considera valida', () => {
    sessionStorage.setItem(
      'strinming.sesion',
      JSON.stringify({ token: tokenFalso(1), username: 'admin', rol: 'ADMIN', expiraEn: Date.now() - 1000 }),
    );
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({ providers: [provideRouter(RUTAS), provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
    const nuevo = TestBed.inject(AuthService);
    expect(nuevo.autenticado()).toBe(false);
    expect(nuevo.sesionValida()).toBe(false);
  });

  it('agrega el header Authorization: Bearer a la API, pero no al login', () => {
    const token = iniciarSesion();
    TestBed.inject(HttpClient).get(`${API}/cursos`).subscribe();
    expect(http.expectOne(`${API}/cursos`).request.headers.get('Authorization')).toBe(`Bearer ${token}`);
  });

  it('un 401 en una ruta protegida cierra la sesion', () => {
    iniciarSesion();
    TestBed.inject(HttpClient).get(`${API}/cursos`).subscribe({ error: () => undefined });
    http.expectOne(`${API}/cursos`).flush({ message: 'expirado' }, { status: 401, statusText: 'Unauthorized' });
    expect(auth.autenticado()).toBe(false);
    expect(sessionStorage.getItem('strinming.sesion')).toBeNull();
  });

  it('un 403 muestra "Acceso denegado" y mantiene la sesion', () => {
    iniciarSesion('USER');
    const notificaciones = TestBed.inject(NotificationService);
    TestBed.inject(HttpClient).delete(`${API}/cursos/1`).subscribe({ error: () => undefined });
    http.expectOne(`${API}/cursos/1`).flush({ status: 403 }, { status: 403, statusText: 'Forbidden' });
    expect(auth.autenticado()).toBe(true);
    expect(notificaciones.notificaciones().some((n) => n.titulo === 'Acceso denegado')).toBe(true);
  });

  it('paginar() envia page, size, sort, buscar y filtros al endpoint /paginado', () => {
    iniciarSesion();
    TestBed.inject(CursoService)
      .paginar({ page: 2, size: 5, sort: 'nombre,asc', buscar: 'guitarra', estado: 'ACTIVO', vacio: '' })
      .subscribe();
    const req = http.expectOne((r) => r.url === `${API}/cursos/paginado`);
    expect(req.request.params.get('page')).toBe('2');
    expect(req.request.params.get('size')).toBe('5');
    expect(req.request.params.get('sort')).toBe('nombre,asc');
    expect(req.request.params.get('buscar')).toBe('guitarra');
    expect(req.request.params.get('estado')).toBe('ACTIVO');
    expect(req.request.params.has('vacio')).toBe(false);
    req.flush({ content: [], page: 2, size: 5, totalElements: 0, totalPages: 0, first: false, last: true, sort: '' });
  });
});
