import { Routes } from '@angular/router';
import { authGuard, invitadoGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'inicio' },

  // Publicas
  {
    path: 'login',
    title: 'Iniciar sesión | STRINMING',
    canActivate: [invitadoGuard],
    loadComponent: () => import('./pages/auth/login').then((m) => m.Login),
  },
  {
    path: 'registro',
    title: 'Registro | STRINMING',
    canActivate: [invitadoGuard],
    loadComponent: () => import('./pages/auth/registro').then((m) => m.Registro),
  },

  // Protegidas (requieren JWT)
  {
    path: '',
    canActivateChild: [authGuard],
    children: [
      {
        path: 'inicio',
        title: 'Inicio | STRINMING',
        loadComponent: () => import('./pages/inicio/inicio').then((m) => m.Inicio),
      },
      {
        path: 'cursos',
        title: 'Cursos | STRINMING',
        loadComponent: () => import('./pages/cursos/curso-list').then((m) => m.CursoList),
      },
      {
        path: 'cursos/nuevo',
        title: 'Nuevo curso | STRINMING',
        loadComponent: () => import('./pages/cursos/curso-form').then((m) => m.CursoForm),
      },
      {
        path: 'cursos/:id/editar',
        title: 'Editar curso | STRINMING',
        loadComponent: () => import('./pages/cursos/curso-form').then((m) => m.CursoForm),
      },
      {
        path: 'tutors',
        title: 'Tutors | STRINMING',
        loadComponent: () => import('./pages/tutors/tutor-list').then((m) => m.TutorList),
      },
      {
        path: 'tutors/nuevo',
        title: 'Nuevo tutor | STRINMING',
        loadComponent: () => import('./pages/tutors/tutor-form').then((m) => m.TutorForm),
      },
      {
        path: 'tutors/:id/editar',
        title: 'Editar tutor | STRINMING',
        loadComponent: () => import('./pages/tutors/tutor-form').then((m) => m.TutorForm),
      },
      {
        path: 'instrumentos',
        title: 'Instrumentos | STRINMING',
        loadComponent: () => import('./pages/instrumentos/instrumento-list').then((m) => m.InstrumentoList),
      },
      {
        path: 'instrumentos/nuevo',
        title: 'Nuevo instrumento | STRINMING',
        loadComponent: () => import('./pages/instrumentos/instrumento-form').then((m) => m.InstrumentoForm),
      },
      {
        path: 'instrumentos/:id/editar',
        title: 'Editar instrumento | STRINMING',
        loadComponent: () => import('./pages/instrumentos/instrumento-form').then((m) => m.InstrumentoForm),
      },
      {
        path: 'sesiones',
        title: 'Sesiones | STRINMING',
        loadComponent: () => import('./pages/sesiones/sesion-list').then((m) => m.SesionList),
      },
      {
        path: 'sesiones/nuevo',
        title: 'Nueva sesión | STRINMING',
        loadComponent: () => import('./pages/sesiones/sesion-form').then((m) => m.SesionForm),
      },
      {
        path: 'sesiones/:id/editar',
        title: 'Editar sesión | STRINMING',
        loadComponent: () => import('./pages/sesiones/sesion-form').then((m) => m.SesionForm),
      },
    ],
  },

  {
    path: '**',
    title: 'Página no encontrada | STRINMING',
    loadComponent: () => import('./pages/not-found/not-found').then((m) => m.NotFound),
  },
];
