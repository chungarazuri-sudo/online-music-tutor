import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { ApiError } from '../models/api-error';
import { AuthService } from './auth.service';
import { NotificationService } from './notification.service';

/**
 * Traduce los errores HTTP del backend a mensajes claros para el usuario.
 * Los componentes solo tienen que detener su indicador de carga.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const notificaciones = inject(NotificationService);
  const esAuth = req.url.startsWith(`${environment.apiUrl}/auth/`);

  return next(req).pipe(
    catchError((err: unknown) => {
      if (err instanceof HttpErrorResponse) {
        const api = err.error as Partial<ApiError> | null;
        const mensajeApi = typeof api?.message === 'string' ? api.message : null;
        const detalles = Array.isArray(api?.details) ? api.details : [];

        switch (err.status) {
          case 0:
            notificaciones.error(
              'No se pudo conectar con el servidor. Verifica que el backend esté corriendo en el puerto 8080.',
              [],
              'Sin conexión',
            );
            break;
          case 400:
            notificaciones.error(mensajeApi ?? 'Los datos enviados no son válidos.', detalles, 'Datos inválidos');
            break;
          case 401:
            if (esAuth) {
              notificaciones.error(mensajeApi ?? 'Usuario o contraseña incorrectos.', [], 'No autorizado');
            } else {
              notificaciones.aviso('Tu sesión expiró. Vuelve a iniciar sesión.', 'Sesión expirada');
              auth.logout();
            }
            break;
          case 404:
            notificaciones.error(mensajeApi ?? 'El registro no existe.', [], 'No encontrado');
            break;
          case 409:
            notificaciones.error(
              'No se puede completar la operación porque el registro está en uso o ya existe.',
              [],
              'Conflicto',
            );
            break;
          default:
            notificaciones.error('Ocurrió un error inesperado en el servidor. Inténtalo nuevamente.', [], 'Error del servidor');
        }
      }
      return throwError(() => err);
    }),
  );
};
