import { Component, inject } from '@angular/core';
import { ConfirmService } from '../../core/confirm.service';

/** Modal de confirmacion (Bootstrap) controlado por ConfirmService. */
@Component({
  selector: 'app-confirm-dialog',
  host: { '(document:keydown.escape)': 'confirm.solicitud() && confirm.responder(false)' },
  template: `
    @if (confirm.solicitud(); as s) {
      <div class="modal d-block" tabindex="-1" role="dialog" aria-modal="true" aria-labelledby="confirm-titulo">
        <div class="modal-dialog modal-dialog-centered">
          <div class="modal-content shadow">
            <div class="modal-header">
              <h2 class="modal-title h5" id="confirm-titulo">
                <i class="bi bi-exclamation-triangle text-danger me-2"></i>{{ s.titulo }}
              </h2>
              <button type="button" class="btn-close" aria-label="Cerrar" (click)="confirm.responder(false)"></button>
            </div>
            <div class="modal-body">{{ s.mensaje }}</div>
            <div class="modal-footer">
              <button type="button" class="btn btn-outline-secondary" (click)="confirm.responder(false)">Cancelar</button>
              <button type="button" class="btn btn-danger" (click)="confirm.responder(true)">
                {{ s.textoConfirmar ?? 'Eliminar' }}
              </button>
            </div>
          </div>
        </div>
      </div>
      <div class="modal-backdrop show"></div>
    }
  `,
})
export class ConfirmDialog {
  protected readonly confirm = inject(ConfirmService);
}
