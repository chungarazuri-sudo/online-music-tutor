import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { ConfirmDialog } from './shared/components/confirm-dialog';
import { Navbar } from './shared/components/navbar';
import { ToastContainer } from './shared/components/toast-container';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Navbar, ToastContainer, ConfirmDialog],
  template: `
    @if (auth.autenticado()) {
      <app-navbar />
    }
    <main class="container py-4">
      <router-outlet />
    </main>
    <app-toast-container />
    <app-confirm-dialog />
  `,
})
export class App {
  protected readonly auth = inject(AuthService);
}
