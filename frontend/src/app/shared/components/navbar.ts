import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/auth.service';

/** Barra de navegacion principal (solo visible con sesion iniciada). */
@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  template: `
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary shadow-sm">
      <div class="container">
        <a class="navbar-brand fw-bold" routerLink="/inicio">
          <i class="bi bi-music-note-beamed me-1"></i> STRINMING
        </a>
        <button
          class="navbar-toggler"
          type="button"
          aria-controls="menu-principal"
          [attr.aria-expanded]="abierto()"
          aria-label="Abrir menú"
          (click)="abierto.set(!abierto())"
        >
          <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="menu-principal" [class.show]="abierto()">
          <ul class="navbar-nav me-auto">
            @for (link of links; track link.ruta) {
              <li class="nav-item">
                <a class="nav-link" [routerLink]="link.ruta" routerLinkActive="active" (click)="abierto.set(false)">
                  <i class="bi bi-{{ link.icono }} me-1"></i>{{ link.texto }}
                </a>
              </li>
            }
          </ul>
          <div class="d-flex align-items-center gap-3">
            <span class="navbar-text">
              <i class="bi bi-person-circle me-1"></i>{{ auth.username() }}
              <span class="badge ms-1" [class]="auth.esAdmin() ? 'text-bg-warning' : 'text-bg-light'" title="Rol del usuario">
                {{ auth.rol() }}
              </span>
            </span>
            <button class="btn btn-outline-light btn-sm" type="button" (click)="auth.logout()">
              <i class="bi bi-box-arrow-right me-1"></i>Salir
            </button>
          </div>
        </div>
      </div>
    </nav>
  `,
})
export class Navbar {
  protected readonly auth = inject(AuthService);
  protected readonly abierto = signal(false);
  protected readonly links = [
    { ruta: '/inicio', texto: 'Inicio', icono: 'house' },
    { ruta: '/cursos', texto: 'Cursos', icono: 'journal-bookmark' },
    { ruta: '/tutors', texto: 'Tutors', icono: 'person-video3' },
    { ruta: '/instrumentos', texto: 'Instrumentos', icono: 'boombox' },
    { ruta: '/sesiones', texto: 'Sesiones', icono: 'calendar-event' },
  ];
}
