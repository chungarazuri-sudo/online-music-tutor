# STRINMING — Sistema de Gestión de Tutorías Musicales

Proyecto integrador (T1 + T2 + T3) orientado al **ODS 9: Industria, Innovación e Infraestructura**.

| Carpeta | Contenido | Tecnologías |
|---|---|---|
| [`backend/`](backend/) | API REST (T1, T3) | Java 25, Spring Boot 4.1, Spring Security + JWT, JPA, MySQL, Swagger |
| [`frontend/`](frontend/) | Aplicación web (T2) | Angular 22, Bootstrap 5, Bootstrap Icons |

## Arquitectura

```
┌──────────────────────┐   HTTP + JSON (JWT)   ┌──────────────────────┐   JPA    ┌─────────┐
│ Angular (puerto 4200)│ ────────────────────▶ │ Spring Boot (8080)   │ ───────▶ │  MySQL  │
│ componentes/servicios│ ◀──────────────────── │ controller/service/  │ ◀─────── │ (3306)  │
└──────────────────────┘                       │ repository           │          └─────────┘
                                               └──────────────────────┘
```

## Cómo ejecutar

1. **MySQL** debe estar corriendo antes de iniciar el backend.
2. **Backend:** ver [backend/README.md](backend/README.md). En resumen:
   ```bash
   cd backend
   cp .env.example .env      # completar DB_PASSWORD y JWT_SECRET
   mvn spring-boot:run       # http://localhost:8080
   ```
3. **Frontend** (requiere Node.js 22.22, 24.15 o superior):
   ```bash
   cd frontend
   npm install
   npm start                 # http://localhost:4200
   ```
4. Abrir `http://localhost:4200` e iniciar sesión con **admin / admin123** (rol ADMIN). Las cuentas creadas en **Regístrate** tienen rol USER.
5. Documentación de la API: `http://localhost:8080/swagger-ui.html` (botón **Authorize** para pegar el token).

## Novedades de la T3

- **Token seguro:** el JWT se guarda en `sessionStorage` (se borra al cerrar la pestaña), se valida su expiración y la sesión se cierra sola al vencer.
- **Roles:** ADMIN puede eliminar; USER ve el botón de eliminar bloqueado y, si lo intenta por la API, recibe 403 con el aviso "Acceso denegado".
- **Paginación del servidor** en Cursos, Tutors, Instrumentos y Sesiones: búsqueda, filtro por estado, orden por columna y tamaño de página.
- **Reglas de negocio:** códigos únicos también al editar, no se programan sesiones en cursos inactivos, una sesión completada exige fecha realizada válida y no se elimina un instrumento en uso.
- **Pruebas:** `mvn test` (11 pruebas de integración), `npm test` (16 pruebas) y la colección de Postman (42 peticiones).

## Funcionalidades del frontend (T2)

- **Autenticación:** registro de usuario, login con JWT, cierre de sesión y retorno automático al login si el token expira o es inválido.
- **CRUD completo de 4 entidades:** Cursos, Tutors, Instrumentos y Sesiones de aprendizaje. Cada una tiene un listado con búsqueda y un formulario que sirve para registrar y para editar. Eliminar siempre pide confirmación.
- **Sesiones:** se elige curso y tutor en listas desplegables y los instrumentos con casillas de selección múltiple.
- **Validación en el frontend** con las mismas reglas del backend:
  - Campos obligatorios, sin aceptar textos con solo espacios.
  - Teléfono de 9 dígitos, formato de correo, stock de 0 o más y precio mayor que 0.
  - La fecha de creación del curso no puede ser futura.
  - La descripción de la sesión debe tener entre 10 y 500 caracteres; la fecha realizada es obligatoria si la sesión está completada.
  - En el registro, las dos contraseñas deben coincidir.
- **Mensajes al usuario:** notificaciones de éxito y error. Los errores del backend se muestran con mensajes claros: servidor caído, 400 con detalle, 401, 404, 409 y 500.
- **Experiencia de uso:** indicadores de carga, mensajes cuando una lista está vacía, página 404 y diseño adaptable a móvil.

## Estructura del frontend

```
frontend/src/app/
├── models/      Interfaces TypeScript de cada entidad y enums
├── services/    CrudService<T> genérico + un servicio por entidad (HttpClient)
├── core/        AuthService, interceptores (JWT y errores), guards, notificaciones, confirmación
├── shared/
│   ├── base/        ListaBase y FormularioBase (lógica común reutilizable)
│   ├── components/  navbar, form-field, page-header, buscador, toasts, modal, etc.
│   └── validators/  validadores propios y mensajes de error
└── pages/       auth, inicio, cursos, tutors, instrumentos, sesiones, not-found
```

## Pruebas

- **Backend:** colección de Postman [backend/T1_GRUPO_02.postman_collection.json](backend/T1_GRUPO_02.postman_collection.json).
- **Backend automatizado:** `cd backend && mvn test` (H2 en memoria, no necesita MySQL).
- **Frontend:** `cd frontend && npm test` ejecuta las pruebas unitarias (guard, interceptores, sesión y paginación).

## Control de versiones

Cada funcionalidad se desarrolló en su propia rama (`feature/*`, `fix/*`, `docs/*`) y se integró a `main` con un merge. Para ver el historial:

```bash
git log --graph --oneline --all
```
