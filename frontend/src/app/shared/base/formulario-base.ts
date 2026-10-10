import { Directive, OnInit, computed, inject, input, signal } from '@angular/core';
import { FormGroup } from '@angular/forms';
import { Router } from '@angular/router';
import { NotificationService } from '../../core/notification.service';
import { CrudService } from '../../services/crud.service';

/**
 * Logica comun de los formularios de registro y edicion.
 * La misma pantalla sirve para crear (/x/nuevo) y para editar (/x/:id/editar).
 */
@Directive()
export abstract class FormularioBase<T extends { id?: number }, TReq = T> implements OnInit {
  protected abstract readonly servicio: CrudService<T, TReq>;
  protected abstract readonly form: FormGroup;
  /** Ruta del listado al que se vuelve al guardar o cancelar, ej. '/cursos'. */
  protected abstract readonly rutaLista: string;
  /** Carga los datos de un registro existente en el formulario. */
  protected abstract llenarFormulario(entidad: T): void;
  /** Arma el cuerpo que se envia al backend a partir del formulario. */
  protected abstract construirPeticion(): TReq;
  /** Mensaje de exito, ej. 'Curso actualizado correctamente.' */
  protected abstract mensajeExito(edicion: boolean): string;

  /** Parametro :id de la ruta (llega por withComponentInputBinding). */
  readonly id = input<string>();

  protected readonly router = inject(Router);
  protected readonly notificaciones = inject(NotificationService);

  protected readonly esEdicion = computed(() => !!this.id());
  protected readonly cargando = signal(false);
  protected readonly guardando = signal(false);

  protected idNumerico(): number | null {
    const id = Number(this.id());
    return Number.isInteger(id) && id > 0 ? id : null;
  }

  ngOnInit(): void {
    this.cargarRegistro();
  }

  protected cargarRegistro(): void {
    if (!this.esEdicion()) return;
    const id = this.idNumerico();
    if (id === null) {
      this.router.navigate([this.rutaLista]);
      return;
    }
    this.cargando.set(true);
    this.servicio.obtener(id).subscribe({
      next: (entidad) => {
        this.llenarFormulario(entidad);
        this.cargando.set(false);
      },
      // El interceptor ya mostro el error (ej. 404); se vuelve a la lista
      error: () => this.router.navigate([this.rutaLista]),
    });
  }

  protected guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notificaciones.aviso('Revisa los campos marcados en rojo antes de guardar.', 'Formulario incompleto');
      return;
    }
    this.guardando.set(true);
    const peticion = this.construirPeticion();
    const id = this.idNumerico();
    const operacion = id !== null ? this.servicio.actualizar(id, peticion) : this.servicio.crear(peticion);

    operacion.subscribe({
      next: () => {
        this.notificaciones.exito(this.mensajeExito(id !== null));
        this.router.navigate([this.rutaLista]);
      },
      error: () => this.guardando.set(false),
    });
  }
}
