import { DestroyRef, Directive, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { Subscription, debounceTime, distinctUntilChanged, skip } from 'rxjs';
import { AuthService } from '../../core/auth.service';
import { ConfirmService } from '../../core/confirm.service';
import { NotificationService } from '../../core/notification.service';
import { CrudService } from '../../services/crud.service';

/** Tamanos de pagina que puede elegir el usuario. */
export const TAMANOS_PAGINA = [5, 10, 20, 50];

/**
 * Logica comun de las pantallas de listado con paginacion del lado del servidor:
 * cada cambio de pagina, tamano, orden, busqueda o filtro pide al backend solo la pagina necesaria
 * (GET /api/{modulo}/paginado). Tambien maneja la eliminacion con confirmacion.
 */
@Directive()
export abstract class ListaBase<T extends { id?: number }> implements OnInit {
  protected abstract readonly servicio: CrudService<T, any>;
  /** Nombre en singular para los mensajes, ej. 'curso'. */
  protected abstract readonly entidad: string;
  /** Orden inicial, ej. 'nombre,asc'. */
  protected abstract readonly ordenInicial: string;
  /** Como se nombra el registro en el modal de confirmacion. */
  protected abstract describir(item: T): string;
  /** Aviso extra al eliminar (ej. que tambien se borran sus sesiones). */
  protected advertenciaEliminar(_item: T): string {
    return '';
  }

  protected readonly auth = inject(AuthService);
  private readonly confirm = inject(ConfirmService);
  private readonly notificaciones = inject(NotificationService);
  private readonly destroyRef = inject(DestroyRef);
  private peticion?: Subscription;

  protected readonly tamanosPagina = TAMANOS_PAGINA;
  protected readonly items = signal<T[]>([]);
  protected readonly cargando = signal(true);
  protected readonly eliminando = signal<number | null>(null);

  /** Texto que escribe el usuario; se envia al backend 350 ms despues de dejar de escribir. */
  protected readonly busqueda = signal('');
  private readonly busquedaAplicada = signal('');
  protected readonly filtros = signal<Record<string, string>>({});

  protected readonly pagina = signal(0);
  protected readonly tamano = signal(10);
  protected readonly orden = signal('');
  protected readonly total = signal(0);
  protected readonly totalPaginas = signal(0);

  /** true si no hay busqueda ni filtros: sirve para distinguir "no hay registros" de "no hay coincidencias". */
  protected readonly sinFiltros = computed(
    () => !this.busquedaAplicada().trim() && Object.values(this.filtros()).every((v) => !v),
  );

  private readonly busqueda$ = toObservable(this.busqueda);

  ngOnInit(): void {
    this.orden.set(this.ordenInicial);
    this.busqueda$
      .pipe(skip(1), debounceTime(350), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe((texto) => {
        this.busquedaAplicada.set(texto);
        this.pagina.set(0);
        this.cargar();
      });
    this.cargar();
  }

  /** Valor actual de un filtro (ej. 'estado'). */
  protected filtro(clave: string): string {
    return this.filtros()[clave] ?? '';
  }

  protected filtrar(clave: string, valor: string): void {
    this.filtros.update((f) => ({ ...f, [clave]: valor }));
    this.pagina.set(0);
    this.cargar();
  }

  protected irAPagina(pagina: number): void {
    if (pagina < 0 || pagina >= this.totalPaginas() || pagina === this.pagina()) return;
    this.pagina.set(pagina);
    this.cargar();
  }

  protected cambiarTamano(tamano: number): void {
    this.tamano.set(tamano);
    this.pagina.set(0);
    this.cargar();
  }

  /** Primer clic: ascendente; segundo clic sobre la misma columna: descendente. */
  protected ordenarPor(campo: string): void {
    const [actual, direccion] = this.orden().split(',');
    const nueva = actual === campo && direccion === 'asc' ? 'desc' : 'asc';
    this.orden.set(`${campo},${nueva}`);
    this.pagina.set(0);
    this.cargar();
  }

  protected cargar(): void {
    this.peticion?.unsubscribe();
    this.cargando.set(true);
    this.peticion = this.servicio
      .paginar({
        page: this.pagina(),
        size: this.tamano(),
        sort: this.orden(),
        buscar: this.busquedaAplicada().trim(),
        ...this.filtros(),
      })
      .subscribe({
        next: (res) => {
          // Si la pagina quedo vacia (ej. se elimino el ultimo registro), se muestra la anterior
          if (!res.content.length && res.page > 0 && res.totalPages > 0) {
            this.pagina.set(res.totalPages - 1);
            this.cargar();
            return;
          }
          this.items.set(res.content);
          this.total.set(res.totalElements);
          this.totalPaginas.set(res.totalPages);
          this.cargando.set(false);
        },
        error: () => this.cargando.set(false),
      });
  }

  protected async eliminar(item: T): Promise<void> {
    const confirmado = await this.confirm.preguntar({
      titulo: `Eliminar ${this.entidad}`,
      mensaje: `¿Seguro que deseas eliminar ${this.describir(item)}? ${this.advertenciaEliminar(item)}Esta acción no se puede deshacer.`,
    });
    if (!confirmado || item.id === undefined) return;

    const id = item.id;
    this.eliminando.set(id);
    this.servicio.eliminar(id).subscribe({
      next: () => {
        this.eliminando.set(null);
        this.notificaciones.exito(`Se eliminó ${this.describir(item)}.`);
        this.cargar();
      },
      error: () => this.eliminando.set(null),
    });
  }
}
