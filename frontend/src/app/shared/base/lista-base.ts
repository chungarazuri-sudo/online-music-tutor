import { Directive, OnInit, computed, inject, signal } from '@angular/core';
import { ConfirmService } from '../../core/confirm.service';
import { NotificationService } from '../../core/notification.service';
import { CrudService } from '../../services/crud.service';

/** Minusculas y sin tildes, para que "musica" encuentre "Música". */
export function normalizar(texto: string): string {
  return texto.toLowerCase().normalize('NFD').replace(/\p{Diacritic}/gu, '');
}

/**
 * Logica comun de las pantallas de listado: cargar, buscar y eliminar con confirmacion.
 * Cada lista concreta solo define su servicio y como se busca/describe un registro.
 */
@Directive()
export abstract class ListaBase<T extends { id?: number }> implements OnInit {
  protected abstract readonly servicio: CrudService<T, any>;
  /** Nombre en singular para los mensajes, ej. 'curso'. */
  protected abstract readonly entidad: string;
  /** Texto en el que se busca (nombre, codigo, etc.). */
  protected abstract textoBusqueda(item: T): string;
  /** Como se nombra el registro en el modal de confirmacion. */
  protected abstract describir(item: T): string;
  /** Aviso extra al eliminar (ej. que tambien se borran sus sesiones). */
  protected advertenciaEliminar(_item: T): string {
    return '';
  }
  /** Filtro adicional (ej. por estado); por defecto no filtra nada. */
  protected filtroExtra(_item: T): boolean {
    return true;
  }

  private readonly confirm = inject(ConfirmService);
  private readonly notificaciones = inject(NotificationService);

  protected readonly items = signal<T[]>([]);
  protected readonly cargando = signal(true);
  protected readonly busqueda = signal('');
  protected readonly eliminando = signal<number | null>(null);

  protected readonly filtrados = computed(() => {
    const q = normalizar(this.busqueda().trim());
    return this.items().filter(
      (item) => this.filtroExtra(item) && (!q || normalizar(this.textoBusqueda(item)).includes(q)),
    );
  });

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.servicio.listar().subscribe({
      next: (datos) => {
        this.items.set(datos);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false),
    });
  }

  protected async eliminar(item: T): Promise<void> {
    const confirmado = await this.confirm.preguntar({
      titulo: `Eliminar ${this.entidad}`,
      mensaje: `¿Seguro que deseas eliminar ${this.describir(item)}? ${this.advertenciaEliminar(item)}Esta accion no se puede deshacer.`,
    });
    if (!confirmado || item.id === undefined) return;

    const id = item.id;
    this.eliminando.set(id);
    this.servicio.eliminar(id).subscribe({
      next: () => {
        this.items.update((lista) => lista.filter((x) => x.id !== id));
        this.eliminando.set(null);
        this.notificaciones.exito(`Se elimino ${this.describir(item)}.`);
      },
      error: () => this.eliminando.set(null),
    });
  }
}
