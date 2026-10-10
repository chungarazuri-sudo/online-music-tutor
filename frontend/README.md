# STRINMING — Frontend (Angular)

Interfaz web del sistema de gestión de tutorías musicales. Consume la API REST de [`../backend`](../backend).

## Requisitos

- Node.js 22.22, 24.15 o superior, y npm
- El backend corriendo en `http://localhost:8080` (la URL se configura en `src/environments/environment.ts`)

## Comandos

| Comando | Descripción |
|---|---|
| `npm install` | Instala las dependencias |
| `npm start` | Servidor de desarrollo en `http://localhost:4200` |
| `npm run build` | Compila para producción en `dist/frontend` |
| `npm test` | Ejecuta las pruebas unitarias (Vitest) |

## Rutas

| Ruta | Pantalla | Acceso |
|---|---|---|
| `/login`, `/registro` | Inicio de sesión y registro | Público |
| `/inicio` | Panel con totales, próximas sesiones y accesos rápidos | Con sesión |
| `/cursos`, `/cursos/nuevo`, `/cursos/:id/editar` | CRUD de cursos | Con sesión |
| `/tutors`, `/tutors/nuevo`, `/tutors/:id/editar` | CRUD de tutors | Con sesión |
| `/instrumentos`, `/instrumentos/nuevo`, `/instrumentos/:id/editar` | CRUD de instrumentos | Con sesión |
| `/sesiones`, `/sesiones/nuevo`, `/sesiones/:id/editar` | CRUD de sesiones | Con sesión |
| cualquier otra | Página 404 | Público |

Las rutas protegidas usan `authGuard`. Si no hay sesión, redirige a `/login?returnUrl=...` y, después del login, vuelve a la página pedida.

## Decisiones técnicas

- **Componentes standalone con signals:** Angular 22 funciona sin zone.js y con `OnPush` por defecto. Todo el estado de los componentes vive en signals para que la vista se actualice sola.
- **Formularios reactivos tipados:** se usan `NonNullableFormBuilder` y validadores propios en `shared/validators`.
- **`FormField`:** componente que muestra la etiqueta y el mensaje de error de cada campo. Escucha `control.events` para actualizarse con `OnPush`.
- **Reutilización:**
  - `CrudService<T>` concentra las 5 llamadas REST.
  - `ListaBase` y `FormularioBase` contienen la lógica común de las pantallas de listado y de formulario.
- **Manejo de errores centralizado:** `errorInterceptor` traduce cada código HTTP a una notificación. `authInterceptor` agrega el token JWT a cada petición.
