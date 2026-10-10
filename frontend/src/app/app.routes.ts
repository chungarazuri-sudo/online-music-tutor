import { Routes } from '@angular/router';
import { authGuard, invitadoGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'inicio' },

  // Publicas
  {
    path: 'login',
    title: 'Iniciar sesion | STRINMING',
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
    ],
  },

  {
    path: '**',
    title: 'Pagina no encontrada | STRINMING',
    loadComponent: () => import('./pages/not-found/not-found').then((m) => m.NotFound),
  },
];
