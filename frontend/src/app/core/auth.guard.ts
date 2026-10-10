import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

/** Solo deja pasar a usuarios con sesion iniciada. */
export const authGuard: CanActivateFn = (_route, state) => {
  if (inject(AuthService).autenticado()) {
    return true;
  }
  return inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
};

/** Evita que un usuario con sesion vuelva a ver login o registro. */
export const invitadoGuard: CanActivateFn = () => {
  if (!inject(AuthService).autenticado()) {
    return true;
  }
  return inject(Router).createUrlTree(['/inicio']);
};
