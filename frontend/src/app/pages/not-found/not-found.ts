import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-not-found',
  imports: [RouterLink],
  template: `
    <div class="text-center py-5">
      <div class="display-1 fw-bold text-primary">404</div>
      <p class="lead mb-4">La página que buscas no existe.</p>
      <a routerLink="/inicio" class="btn btn-primary"><i class="bi bi-house me-1"></i>Volver al inicio</a>
    </div>
  `,
})
export class NotFound {}
