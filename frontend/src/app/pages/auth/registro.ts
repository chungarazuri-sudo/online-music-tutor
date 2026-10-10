import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { NotificationService } from '../../core/notification.service';
import { FormField } from '../../shared/components/form-field';
import { igualA, requerido } from '../../shared/validators/validadores';

@Component({
  selector: 'app-registro',
  imports: [ReactiveFormsModule, RouterLink, FormField],
  templateUrl: './auth-card.html',
  host: { class: 'd-block' },
})
export class Registro {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly notificaciones = inject(NotificationService);

  protected readonly modo: 'login' | 'registro' = 'registro';
  protected readonly enviando = signal(false);
  protected readonly verPassword = signal(false);

  protected readonly form = inject(NonNullableFormBuilder).group({
    username: ['', [requerido, Validators.minLength(3), Validators.maxLength(50)]],
    email: ['', [requerido, Validators.email]],
    password: ['', [requerido, Validators.minLength(6)]],
    confirmar: ['', [requerido, igualA('password')]],
  });

  constructor() {
    // Si cambia la contrasena, se vuelve a validar la confirmacion
    this.form.controls.password.valueChanges
      .pipe(takeUntilDestroyed())
      .subscribe(() => this.form.controls.confirmar.updateValueAndValidity());
  }

  enviar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    const { username, email, password } = this.form.getRawValue();
    this.auth.registrar({ username: username.trim(), email: email.trim(), password }).subscribe({
      next: () => {
        this.notificaciones.exito('Cuenta creada. Ya puedes iniciar sesion.', 'Registro exitoso');
        this.router.navigate(['/login'], { queryParams: { username: username.trim() } });
      },
      error: () => this.enviando.set(false),
    });
  }
}
