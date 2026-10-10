import { Injectable, signal } from '@angular/core';

export interface OpcionesConfirmacion {
  titulo: string;
  mensaje: string;
  textoConfirmar?: string;
}

interface Solicitud extends OpcionesConfirmacion {
  resolver: (respuesta: boolean) => void;
}

/**
 * Abre el modal de confirmacion (ConfirmDialog) y devuelve la respuesta del usuario.
 * Uso: `if (await confirm.preguntar({ titulo, mensaje })) { ... }`
 */
@Injectable({ providedIn: 'root' })
export class ConfirmService {
  readonly solicitud = signal<Solicitud | null>(null);

  preguntar(opciones: OpcionesConfirmacion): Promise<boolean> {
    return new Promise((resolver) => this.solicitud.set({ ...opciones, resolver }));
  }

  responder(respuesta: boolean): void {
    this.solicitud()?.resolver(respuesta);
    this.solicitud.set(null);
  }
}
