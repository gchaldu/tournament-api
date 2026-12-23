---
id: team
status: approved
---

# Registro y consulta de equipos de un torneo

## Resumen

Se crea la feature `team` con el flujo `TeamController` → `TeamService` → `TeamRepository`. `TeamService` valida que el torneo exista mediante `tournament.api.TournamentApi`, implementada por `TournamentService`, y `TeamMapper` convierte entre la entidad y los DTOs. Flyway crea la tabla `team` con su relación a `tournament`; el handler global existente responde los errores de validación, los torneos inexistentes y los nombres repetidos, sin cambios.

## Endpoints

| Método | Ruta | Recibe | Devuelve |
|--------|------|--------|----------|
| POST | `/api/v1/tournaments/{tournamentId}/teams` | `tournamentId: Long` por ruta y `TeamRequest` en el body | `TeamResponse` |
| GET | `/api/v1/tournaments/{tournamentId}/teams` | `tournamentId: Long` por ruta | `List<TeamResponse>` |

## Modelo de datos

- **Tabla:** `team`.
  - **Columnas:**
    - `id BIGINT`: clave primaria generada por identidad; se expone como `Long`.
    - `name VARCHAR(100) NOT NULL`: conserva el nombre recibido y distingue mayúsculas de minúsculas.
    - `tournament_id BIGINT NOT NULL`: clave foránea a `tournament(id)`; se expone como `Long`.
  - **Restricciones:** `uk_team_tournament_name UNIQUE (tournament_id, name)` garantiza que el nombre no se repita dentro del mismo torneo y permite repetirlo en torneos distintos.
- **Migración:** `V2__create_team.sql`.

## Clases por capa

### `team.controller`

- `TeamController`: atiende el alta y el listado dentro de la ruta de un torneo, y delega en `TeamService`. Marca el body del alta con `@Valid`; responde 201 al crear y 200 al listar, sin atrapar excepciones.

### `team.service`

- `TeamService`: coordina las transacciones y usa `TeamRepository`, `TeamMapper` y `TournamentApi`.
  - `createTeam`: valida que el torneo exista, rechaza el nombre si ya está registrado en ese torneo, guarda el equipo con el `tournamentId` recibido y devuelve su response.
  - `listTeams`: valida que el torneo exista antes de consultar, obtiene solo sus equipos ordenados por id ascendente y los convierte a responses.

### `team.repository`

- `TeamRepository`: extiende `JpaRepository<Team, Long>` y declara `existsByTournamentIdAndName(...)` para la unicidad dentro del torneo y `findAllByTournamentIdOrderByIdAsc(...)` para el listado filtrado y ordenado.

### `team.model`

- `Team`: entidad JPA mapeada a `team`, con `Long id`, `String name` y `Long tournamentId`. El id se genera con la estrategia de identidad de la base y la relación se conserva como una clave escalar, sin depender de la entidad `Tournament`.

### `team.dto`

- `TeamRequest`: record con `String name`, sin id ni `tournamentId`, porque el torneo llega por la ruta.
  - `name` lleva `@NotBlank` y `@Size(max = 100)`, con mensajes en castellano.
- `TeamResponse`: record con `Long id`, `String name` y `Long tournamentId`.

### `team.mapper`

- `TeamMapper`: componente con `toEntity(TeamRequest, Long tournamentId)` y `toResponse(Team)`; solo copia los datos y no contiene validaciones ni reglas de negocio.

### `team.exception`

- `TeamNameAlreadyExistsException`: extiende `BusinessRuleException` y construye el mensaje `El torneo con id <tournamentId> ya tiene un equipo con el nombre <name>`. El handler global existente lo convierte en un `ProblemDetail` 409.

### `tournament.api`

- `TournamentApi`: interfaz con `validateTournamentExists(Long id)`, el único contrato que `team` necesita de la feature `tournament`. No expone DTOs del controller ni entidades.

### `tournament.service`

- `TournamentService`: se modifica para implementar `TournamentApi`. `validateTournamentExists` comprueba la existencia por id en `TournamentRepository` y, si no existe, lanza la `TournamentNotFoundException` ya existente, cuyo mensaje es `No existe el torneo con id <id>` y cuya respuesta es 404.

### `team` (tests)

- `TeamScenarioTests`: prueba E1 a E8 con la aplicación completa, `MockMvc`, Testcontainers y las clases reales. Vive directamente en el paquete de la feature, usa `@Sql("/db/clean.sql")` y arma los torneos y equipos iniciales mediante los endpoints.
- El script `src/test/resources/db/clean.sql` incorpora `team` al `TRUNCATE ... RESTART IDENTITY CASCADE`, junto con `tournament`, para aislar cada test y reiniciar los ids.

## Alternativas

- **Decisión:** Cómo validar desde `team` que el torneo exista.
  - **Opción elegida:** Agregar `TournamentApi` en `tournament.api` e implementarla en `TournamentService`.
  - **Opciones descartadas:** usar `TournamentRepository` o `TournamentService` directamente desde `TeamService`, o duplicar la consulta y el error de torneo inexistente en `team`.
  - **Motivo:** la interfaz expone solo la operación necesaria, reutiliza el 404 y su mensaje, y respeta la regla de que una feature usa de otra únicamente su subpaquete `api`.

- **Decisión:** Cómo representar la pertenencia de un equipo a un torneo.
  - **Opción elegida:** Mantener `tournamentId` como campo escalar en `Team` y la clave foránea en PostgreSQL.
  - **Opciones descartadas:** una asociación JPA `@ManyToOne` a la entidad `Tournament`, o una relación solo en Java sin clave foránea.
  - **Motivo:** la clave escalar evita que `team` dependa del modelo interno de otra feature, mientras la base garantiza la integridad referencial.

- **Decisión:** Cómo garantizar la unicidad del nombre dentro del torneo.
  - **Opción elegida:** Consulta previa en `TeamService` y restricción única compuesta `(tournament_id, name)` en PostgreSQL, ambas sensibles a mayúsculas y minúsculas.
  - **Opciones descartadas:** validar solo en memoria, usar una restricción única global sobre `name`, o confiar únicamente en la consulta previa.
  - **Motivo:** la consulta permite responder el 409 de E5 con una excepción de negocio, y la restricción compuesta preserva el alcance por torneo y evita duplicados ante altas concurrentes.

- **Decisión:** Cómo garantizar el orden del listado.
  - **Opción elegida:** Consulta derivada `findAllByTournamentIdOrderByIdAsc(...)` en el repository.
  - **Opciones descartadas:** ordenar en memoria en el service o confiar en el orden predeterminado de una consulta sin `OrderBy`.
  - **Motivo:** la consulta expresa el filtro por torneo y el orden exigido por E2 directamente en el acceso a datos.
