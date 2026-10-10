import { Component, inject } from '@angular/core';
import { NotificationService } from '../../core/notification.service';

const ICONOS: Record<string, string> = {
  success: 'check-circle-fill',
  danger: 'x-octagon-fill',
  warning: 'exclamation-triangle-fill',
  info: 'info-circle-fill',
};

/** Muestra las notificaciones del NotificationService en la esquina de la pantalla. */
@Component({
  selector: 'app-toast-container',
  template: `
    <div class="toast-container position-fixed end-0 p-3" aria-live="polite">
      @for (n of notificaciones.notificaciones(); track n.id) {
        <div class="toast show border-0 shadow" role="alert">
          <div class="toast-header text-bg-{{ n.tipo }}">
            <i class="bi bi-{{ iconos[n.tipo] }} me-2"></i>
            <strong class="me-auto">{{ n.titulo }}</strong>
            <button type="button" class="btn-close btn-close-white" aria-label="Cerrar" (click)="notificaciones.cerrar(n.id)"></button>
          </div>
          <div class="toast-body">
            {{ n.mensaje }}
            @if (n.detalles.length) {
              <ul class="mb-0 mt-2 small ps-3">
                @for (d of n.detalles; track $index) {
                  <li>{{ d }}</li>
                }
              </ul>
            }
          </div>
        </div>
      }
    </div>
  `,
  styles: `
    /* Debajo de la barra de navegacion para no tapar el boton Salir */
    .toast-container { top: 3.5rem; z-index: 1090; }
  `,
})
export class ToastContainer {
  protected readonly notificaciones = inject(NotificationService);
  protected readonly iconos = ICONOS;
}
