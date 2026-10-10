import { Component, OnInit, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { NotificationService } from '../../core/notification.service';
import { FormField } from '../../shared/components/form-field';
import { requerido } from '../../shared/validators/validadores';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink, FormField],
  templateUrl: './auth-card.html',
  host: { class: 'd-block' },
})
export class Login implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly notificaciones = inject(NotificationService);

  /** Ruta a la que volver despues del login (query param ?returnUrl=). */
  readonly returnUrl = input<string>();
  /** Usuario recien registrado (query param ?username=). */
  readonly username = input<string>();

  protected readonly modo: 'login' | 'registro' = 'login';
  protected readonly enviando = signal(false);
  protected readonly verPassword = signal(false);

  protected readonly form = inject(NonNullableFormBuilder).group({
    username: ['', requerido],
    password: ['', requerido],
    email: [''],
    confirmar: [''],
  });

  ngOnInit(): void {
    const username = this.username();
    if (username) this.form.patchValue({ username });
  }

  enviar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    const { username, password } = this.form.getRawValue();
    this.auth.login({ username: username.trim(), password }).subscribe({
      next: (res) => {
        this.notificaciones.exito(`Bienvenido(a), ${res.username}.`);
        this.router.navigateByUrl(this.returnUrl() || '/inicio');
      },
      error: () => this.enviando.set(false),
    });
  }
}
