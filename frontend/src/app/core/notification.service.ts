import { Injectable, signal } from '@angular/core';

export type TipoNotificacion = 'success' | 'danger' | 'warning' | 'info';

export interface Notificacion {
  id: number;
  tipo: TipoNotificacion;
  titulo: string;
  mensaje: string;
  detalles: string[];
}

const DURACION_MS: Record<TipoNotificacion, number> = {
  success: 4000,
  info: 4000,
  warning: 6000,
  danger: 8000,
};

/** Muestra mensajes tipo toast (exito, error, aviso) en cualquier parte de la app. */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  private siguienteId = 1;
  readonly notificaciones = signal<Notificacion[]>([]);

  exito(mensaje: string, titulo = 'Listo'): void {
    this.mostrar('success', titulo, mensaje);
  }

  error(mensaje: string, detalles: string[] = [], titulo = 'Error'): void {
    this.mostrar('danger', titulo, mensaje, detalles);
  }

  aviso(mensaje: string, titulo = 'Atencion'): void {
    this.mostrar('warning', titulo, mensaje);
  }

  cerrar(id: number): void {
    this.notificaciones.update((lista) => lista.filter((n) => n.id !== id));
  }

  private mostrar(tipo: TipoNotificacion, titulo: string, mensaje: string, detalles: string[] = []): void {
    const id = this.siguienteId++;
    this.notificaciones.update((lista) => [...lista, { id, tipo, titulo, mensaje, detalles }]);
    setTimeout(() => this.cerrar(id), DURACION_MS[tipo]);
  }
}
