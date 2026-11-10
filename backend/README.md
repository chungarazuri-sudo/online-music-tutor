# Sistema de Gestion de Tutorias Musicales STRINMING

Backend desarrollado con **Spring Boot** para el Proyecto Integrador (T1), orientado al **ODS 9: Industria, Innovacion e Infraestructura**. Permite a una plataforma gestionar sus cursos, tutors, sesiones de aprendizaje y instrumentos, sentando la base para la futura integracion con un frontend en Angular.

## Tecnologias utilizadas
- Java 25
- Spring Boot 4.1 (Web, Data JPA, Security, Validation)
- Spring Security + JWT (jjwt 0.11.5) con roles ADMIN / USER
- springdoc-openapi 3 (Swagger UI)
- JSpecify (`@NullMarked`): el codigo no genera advertencias de nulidad en el IDE
- Base de datos MySQL 8
- Maven

## Arquitectura en capas
```
controller/  -> Expone los endpoints REST
service/     -> Contiene la logica de negocio
repository/  -> Acceso a datos con Spring Data JPA
entity/      -> Entidades JPA (descripcionCorto de datos)
security/    -> JWT, filtros y UserDetailsService
config/      -> Seguridad y CORS
exception/   -> Manejo centralizado de errores
dto/         -> Objetos de transferencia (login/registro)
```

## Modelo de datos (entidades y relaciones)
- **Usuario**: Administrador del sistema para autenticacion (login).
- **Curso**: Programa de estudio de instrumentos musicales (1 Curso -> N Sesiones).
- **Tutor**: Profesor especializado encargado de impartir la clase (1 Tutor -> N Sesiones).
- **SesionAprendizaje**: Relaciona un Curso y un Tutor en una fecha programada; tiene una relacion N:M con Instrumento.
- **Instrumento**: Equipos y herramientas utilizadas en las tutorias musicales.

## Como ejecutar el proyecto

1. Requisitos: JDK 17 o superior, Maven y MySQL 8 instalados (o usar el IDE, ej. IntelliJ/Eclipse/VS Code).
2. **MySQL debe estar corriendo antes de iniciar el backend.** Si no lo esta, la aplicacion no arranca. Datos de conexion:
   - JDBC URL: `jdbc:mysql://localhost:3306/strinmingdb`
   - Usuario: `root`
   - Contrasena: la configurada en tu instalacion de MySQL (variable `DB_PASSWORD`, ver paso 3)

   La base `strinmingdb` se crea sola al primer arranque (`createDatabaseIfNotExist=true`) y las tablas las genera Hibernate (`ddl-auto=update`, que tambien agrega la columna nueva `usuarios.rol` sin borrar datos).

   Al iniciar se garantiza un **usuario administrador** `admin` / `admin123` (configurable con `ADMIN_USERNAME`, `ADMIN_PASSWORD`, `ADMIN_EMAIL`). Si `admin` ya existia, solo se le asigna el rol ADMIN y su contrasena no cambia.
3. Configurar las credenciales. No estan en `application.properties`; se leen de variables de entorno:

   | Variable | Descripcion | Valor por defecto |
   |---|---|---|
   | `DB_URL` | URL JDBC de MySQL | `jdbc:mysql://localhost:3306/strinmingdb?...` |
   | `DB_USERNAME` | Usuario de MySQL | `root` |
   | `DB_PASSWORD` | Contrasena de MySQL | *(obligatoria)* |
   | `JWT_SECRET` | Clave para firmar los JWT, minimo 32 caracteres | *(obligatoria)* |

   La forma mas simple es copiar `.env.example` como `.env` en la carpeta del proyecto y completar los valores. El archivo `.env` esta en `.gitignore`, asi que no se sube al repositorio.
4. Desde la carpeta del proyecto, ejecutar:
   ```bash
   mvn spring-boot:run
   ```
   o compilar y correr el jar:
   ```bash
   mvn clean package -DskipTests
   java -jar target/backend-1.0.0.jar
   ```
5. El servidor levanta en `http://localhost:8080`.

## Swagger / OpenAPI

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Especificacion OpenAPI (JSON): `http://localhost:8080/api-docs`

Para probar endpoints protegidos: ejecutar `POST /api/auth/login`, copiar el `token`, pulsar **Authorize** (candado) y pegarlo. Swagger enviara `Authorization: Bearer <token>` en cada peticion (se recuerda aunque se recargue la pagina).

## Como probar los endpoints (Postman)

Se incluye el archivo `T1_GRUPO_02.postman_collection.json` para importar directamente en Postman. Flujo recomendado de pruebas:

1. **Registrar usuario** — `POST /api/auth/registro`
   ```json
   { "username": "admin", "password": "admin123", "email": "admin@strinming.com" }
   ```
2. **Login** — `POST /api/auth/login` (devuelve el JWT)
   ```json
   { "username": "admin", "password": "admin123" }
   ```
   Copiar el `token` de la respuesta.
3. Para el resto de endpoints, agregar el header:
   ```
   Authorization: Bearer <token>
   ```
4. Probar el CRUD de `Cursos`, `Tutors`, `Instrumentos` y `Sesiones` (ver tabla de endpoints abajo).
5. La carpeta **T3 - Seguridad, roles y paginacion** prueba 401 (sin token / token invalido), 403 (USER intentando eliminar) y los endpoints `/paginado`.

La coleccion completa se puede ejecutar con el Collection Runner (42 peticiones, 50 aserciones).

## Pruebas automatizadas

```bash
mvn test
```
Ejecuta `ApiIntegrationTest` (11 pruebas) sobre una base H2 en memoria, sin tocar MySQL: login y token, 401, 403 por rol, Swagger con `bearerAuth`, CRUD con reglas de negocio y paginacion.


## Endpoints disponibles

| Metodo | Endpoint | Descripcion | Requiere JWT |
|---|---|---|---|
| POST | /api/auth/registro | Registra un usuario | No |
| POST | /api/auth/login | Autentica y devuelve el token JWT | No |
| GET | /api/cursos | Lista todos los cursos (sin paginar, para listas desplegables) | Si |
| GET | /api/cursos/paginado | Lista paginada: `page`, `size` (max. 50), `sort`, `buscar`, `estado` | Si |
| GET | /api/cursos/{id} | Obtiene un curso | Si |
| POST | /api/cursos | Crea un curso | Si |
| PUT | /api/cursos/{id} | Actualiza un curso | Si |
| DELETE | /api/cursos/{id} | Elimina un curso | Si (solo ADMIN) |
| GET/POST/PUT/DELETE | /api/tutors... | CRUD de tutors (+ `/paginado` con `buscar`) | Si (DELETE solo ADMIN) |
| GET/POST/PUT/DELETE | /api/instrumentos... | CRUD de instrumentos (+ `/paginado` con `buscar`) | Si (DELETE solo ADMIN) |
| GET/POST/PUT/DELETE | /api/sesiones... | CRUD de sesiones (+ `/paginado` con `buscar` y `estado`) | Si (DELETE solo ADMIN) |

Respuesta de `/paginado`:
```json
{ "content": [ ... ], "page": 0, "size": 10, "totalElements": 42, "totalPages": 5, "first": true, "last": false, "sort": "nombre,asc" }
```

## Manejo de errores
La API responde con codigos HTTP consistentes mediante un `GlobalExceptionHandler`:
- `200 OK` / `201 Created` / `204 No Content` — operaciones exitosas
- `400 Bad Request` — validaciones fallidas o reglas de negocio violadas
- `401 Unauthorized` — credenciales invalidas o token ausente/expirado
- `403 Forbidden` — el rol no tiene permiso (USER intentando eliminar)
- `405 Method Not Allowed` — metodo HTTP no soportado en la ruta
- `404 Not Found` — recurso inexistente
- `409 Conflict` — violacion de restricciones de unicidad
- `500 Internal Server Error` — error inesperado

## Seguridad
- Autenticacion **stateless** basada en JWT firmado con HS256 (expira en 8 horas; el token incluye el rol).
- Roles: **ADMIN** (todo) y **USER** (consultar, registrar y editar; no eliminar). Todo usuario registrado es USER.
- Respuestas 401/403 en JSON con el mismo formato que el resto de errores.
- Contrasenas cifradas con **BCrypt**.
- CORS habilitado para `http://localhost:4200` (Angular por defecto), listo para la siguiente entrega del proyecto.

## Control de versiones
Este proyecto debe subirse a un repositorio Git con commits representativos del trabajo de cada integrante del equipo (por capa, por entidad, por funcionalidad, etc.). Sugerencia de flujo:
```bash
git init
git add .
git commit -m "feat: estructura inicial del proyecto y entidades"
git remote add origin <URL_DEL_REPOSITORIO>
git push -u origin main
```

## Autores
_(Completar con los integrantes del equipo, curso, docente y periodo academico)_
