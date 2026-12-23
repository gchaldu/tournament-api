---
id: tournament
status: approved
---

# Registro y consulta de torneos de fútbol

## Resumen

Se crea la feature `tournament` con el flujo `TournamentController` → `TournamentService` → `TournamentRepository`. La entidad `Tournament` se persiste en PostgreSQL mediante Flyway, `TournamentMapper` convierte entre la entidad y los DTOs, y `TournamentRequest` concentra las validaciones de entrada. El handler global existente responde los errores de validación y los torneos inexistentes, sin cambios.

## Endpoints

| Método | Ruta | Recibe | Devuelve |
|--------|------|--------|----------|
| POST | `/api/v1/tournaments` | `TournamentRequest` | `TournamentResponse` |
| GET | `/api/v1/tournaments` | Sin entrada | `List<TournamentResponse>` |
| GET | `/api/v1/tournaments/{id}` | `id: Long` por ruta | `TournamentResponse` |

## Modelo de datos

- **Tabla:** `tournament`.
  - **Columnas:**
    - `id BIGINT`: clave primaria generada por identidad; se expone como `Long`.
    - `name VARCHAR(100) NOT NULL`: admite valores repetidos, sin restricción de unicidad.
    - `start_date DATE NOT NULL`: se expone como `LocalDate`.
    - `end_date DATE NOT NULL`: se expone como `LocalDate`.
- **Migración:** `V1__create_tournament.sql`.

## Clases por capa

### `tournament.controller`

- `TournamentController`: atiende los tres endpoints y delega en `TournamentService`. Marca el body del alta con `@Valid`; responde 201 al crear y 200 al listar o consultar.

### `tournament.service`

- `TournamentService`: coordina las transacciones y usa `TournamentRepository` y `TournamentMapper`.
  - `createTournament`: convierte el request, guarda la entidad y devuelve su response; no comprueba unicidad del nombre.
  - `listTournaments`: obtiene todos los torneos ordenados por id ascendente y los convierte a responses.
  - `findTournament`: busca por id y devuelve el response, o lanza `TournamentNotFoundException`.

### `tournament.repository`

- `TournamentRepository`: extiende `JpaRepository<Tournament, Long>` y declara `findAllByOrderByIdAsc()` para obtener el listado con el orden exigido.

### `tournament.model`

- `Tournament`: entidad JPA mapeada a `tournament`, con `Long id`, `String name`, `LocalDate startDate` y `LocalDate endDate`. El id se genera con la estrategia de identidad de la base.

### `tournament.dto`

- `TournamentRequest`: record con `String name`, `LocalDate startDate` y `LocalDate endDate`, sin id.
  - `name` lleva `@NotBlank` y `@Size(max = 100)`.
  - Las dos fechas llevan `@NotNull`.
  - Un método booleano `isEndDateValid()` lleva `@AssertTrue` y comprueba que `endDate` no sea anterior a `startDate`; acepta el mismo día y devuelve true cuando falta alguna fecha para que la obligatoriedad la informe `@NotNull`.
  - Todas las restricciones tienen mensajes en castellano. El orden inválido agrega a `errors` la entrada `endDateValid`, asociada a la validación de la fecha de fin.
- `TournamentResponse`: record con `Long id`, `String name`, `LocalDate startDate` y `LocalDate endDate`.

### `tournament.mapper`

- `TournamentMapper`: componente con `toEntity(TournamentRequest)` y `toResponse(Tournament)`; solo copia los datos y no contiene validaciones ni reglas de negocio.

### `tournament.exception`

- `TournamentNotFoundException`: extiende `NotFoundException` y construye el mensaje `No existe el torneo con id <id>`. El handler global existente lo convierte en un `ProblemDetail` 404.

### `tournament` (tests)

- `TournamentScenarioTests`: prueba E1 a E7 con la aplicación completa, `MockMvc`, Testcontainers y las clases reales. Vive directamente en el paquete de la feature, usa `@Sql("/db/clean.sql")` y arma el estado inicial mediante los endpoints. El script de limpieza incorpora `TRUNCATE TABLE tournament RESTART IDENTITY CASCADE`.

## Alternativas

- **Decisión:** Dónde validar el orden entre las fechas.
  - **Opción elegida:** Bean Validation en `TournamentRequest`, mediante `isEndDateValid()` con `@AssertTrue`.
  - **Opciones descartadas:** lanzar una excepción de negocio desde el service, que respondería 409, o crear una restricción cruzada propia con anotación y validator, que agrega infraestructura innecesaria para esta única regla.
  - **Motivo:** E7 exige 400 con un `ProblemDetail` y un error para la fecha de fin; esta opción reutiliza el manejo de validación ya implementado y mantiene el controller sin lógica.

- **Decisión:** Cómo garantizar el orden del listado.
  - **Opción elegida:** Consulta derivada `findAllByOrderByIdAsc()` en el repository.
  - **Opciones descartadas:** ordenar en memoria en el service o confiar en el orden predeterminado de `findAll()`.
  - **Motivo:** la consulta expresa el requisito de E3 en el acceso a datos y evita un recorrido adicional o un orden no garantizado.

- **Decisión:** Cómo tratar los nombres repetidos.
  - **Opción elegida:** Permitirlos, sin índice único ni consulta previa de unicidad.
  - **Opciones descartadas:** Restricción única en PostgreSQL o validación de unicidad en el service.
  - **Motivo:** la spec permite explícitamente que dos torneos tengan el mismo nombre.
