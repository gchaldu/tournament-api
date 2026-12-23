---
id: match
status: approved
---

# Registro y consulta de partidos jugados de un torneo

## Resumen

Se crea la feature `match` con el flujo `MatchController` → `MatchService` → `MatchRepository`. `MatchService` valida el torneo mediante la `TournamentApi` existente y la pertenencia de los equipos mediante una nueva `TeamApi`; `MatchMapper` convierte entre la entidad y los DTOs. Flyway crea la tabla `match` con sus claves foráneas y la unicidad del partido por torneo, equipos y fecha; el handler global existente responde los errores sin cambios.

## Endpoints

| Método | Ruta | Recibe | Devuelve |
|--------|------|--------|----------|
| POST | `/api/v1/tournaments/{tournamentId}/matches` | `tournamentId: Long` por ruta y `MatchRequest` en el body | `MatchResponse` |
| GET | `/api/v1/tournaments/{tournamentId}/matches` | `tournamentId: Long` por ruta | `List<MatchResponse>` |

## Modelo de datos

- **Tabla:** `match`.
  - **Columnas:**
    - `id BIGINT`: clave primaria generada por identidad; se expone como `Long`.
    - `tournament_id BIGINT NOT NULL`: clave foránea a `tournament(id)`; se expone como `Long`.
    - `home_team_id BIGINT NOT NULL`: clave foránea a `team(id)` para el equipo local; se expone como `Long`.
    - `away_team_id BIGINT NOT NULL`: clave foránea a `team(id)` para el equipo visitante; se expone como `Long`.
    - `home_goals INTEGER NOT NULL`: goles del equipo local; se expone como `Integer`.
    - `away_goals INTEGER NOT NULL`: goles del equipo visitante; se expone como `Integer`.
    - `match_date DATE NOT NULL`: fecha del partido; se expone como `LocalDate` en el campo `date`.
  - **Restricciones:** `uk_match_tournament_teams_date UNIQUE (tournament_id, home_team_id, away_team_id, match_date)` impide repetir el mismo local, el mismo visitante y la misma fecha dentro de un torneo, pero permite la revancha en otro orden o en otra fecha y los mismos equipos en otros torneos.
- **Migración:** `V3__create_match.sql`.

## Clases por capa

### `match.controller`

- `MatchController`: atiende el alta y el listado dentro de la ruta de un torneo, y delega en `MatchService`. Marca el body del alta con `@Valid`; responde 201 al crear y 200 al listar, sin atrapar excepciones.

### `match.service`

- `MatchService`: coordina las transacciones y usa `MatchRepository`, `MatchMapper`, `TournamentApi` y `TeamApi`.
  - `createMatch`: valida primero que el torneo exista y después que cada equipo exista en ese torneo, convierte el request en entidad, rechaza el partido si ya está registrado con el mismo torneo, local, visitante y fecha, lo guarda y devuelve su response.
  - `listMatches`: valida que el torneo exista antes de consultar, obtiene solo sus partidos ordenados por fecha ascendente y luego por id ascendente, y los convierte a responses. Un torneo sin partidos devuelve una lista vacía.

### `match.repository`

- `MatchRepository`: extiende `JpaRepository<Match, Long>`.
  - `findAllByTournamentIdOrderByDateAscIdAsc(...)` obtiene el listado filtrado y ordenado.
  - `existsDuplicate(Match)` es un método `default` basado en Query by Example que compara `tournamentId`, `homeTeamId`, `awayTeamId` y `date`, e ignora `id`, `homeGoals` y `awayGoals`. Recibe la entidad armada por el mapper y mantiene la consulta dentro del repository sin superar el máximo de tres parámetros por método.

### `match.model`

- `Match`: entidad JPA mapeada a `match`, con `Long id`, `Long tournamentId`, `Long homeTeamId`, `Long awayTeamId`, `Integer homeGoals`, `Integer awayGoals` y `LocalDate date`. El id se genera con la estrategia de identidad de la base, `date` se mapea a `match_date` y las relaciones se conservan como claves escalares, sin depender de las entidades `Tournament` y `Team`.

### `match.dto`

- `MatchRequest`: record con `Long homeTeamId`, `Long awayTeamId`, `Integer homeGoals`, `Integer awayGoals` y `LocalDate date`, sin id ni `tournamentId`, porque el torneo llega por la ruta.
  - Los ids de los equipos y los goles llevan `@NotNull`; los goles llevan además `@PositiveOrZero`.
  - `date` lleva `@NotNull` y `@PastOrPresent`, por lo que acepta el día actual y rechaza fechas futuras.
  - Un método booleano `isTeamSelectionValid()` lleva `@AssertTrue` y comprueba que los ids sean distintos; devuelve true cuando falta alguno para que la obligatoriedad la informe `@NotNull`. Su mensaje es `Los equipos local y visitante deben ser distintos` y agrega a `errors` la entrada `teamSelectionValid`.
  - Todas las restricciones tienen mensajes en castellano.
- `MatchResponse`: record con `Long id`, `Long tournamentId`, `Long homeTeamId`, `Long awayTeamId`, `Integer homeGoals`, `Integer awayGoals` y `LocalDate date`.

### `match.mapper`

- `MatchMapper`: componente con `toEntity(MatchRequest, Long tournamentId)` y `toResponse(Match)`; solo copia los datos y no contiene validaciones ni reglas de negocio.

### `match.exception`

- `MatchAlreadyRegisteredException`: extiende `BusinessRuleException` y construye el mensaje `El torneo con id <tournamentId> ya tiene registrado el partido entre el equipo <homeTeamId> y el equipo <awayTeamId> en la fecha <date>`. El handler global existente lo convierte en un `ProblemDetail` 409.

### `team.api`

- `TeamApi`: interfaz con `validateTeamExistsInTournament(Long id, Long tournamentId)`, el único contrato que `match` necesita de la feature `team`. No expone DTOs del controller ni entidades.

### `team.service`

- `TeamService`: se modifica para implementar `TeamApi`. `validateTeamExistsInTournament` comprueba la existencia del equipo dentro del torneo y, si no cumple, lanza `TeamNotFoundException`. Las operaciones actuales de equipos no cambian.

### `team.repository`

- `TeamRepository`: se modifica para declarar `existsByIdAndTournamentId(...)`, usado por la validación que `TeamService` expone mediante `TeamApi`.

### `team.exception`

- `TeamNotFoundException`: extiende `NotFoundException` y construye el mensaje `No existe el equipo con id <teamId> en el torneo con id <tournamentId>`. El mismo mensaje cubre un equipo inexistente o perteneciente a otro torneo, y el handler global existente responde 404.

### `match` (tests)

- `MatchScenarioTests`: prueba E1 a E10 con la aplicación completa, `MockMvc`, Testcontainers y las clases reales. Vive directamente en el paquete de la feature, usa `@Sql("/db/clean.sql")` y arma los torneos, equipos y partidos iniciales mediante los endpoints.
- El script `src/test/resources/db/clean.sql` incorpora `match` al `TRUNCATE ... RESTART IDENTITY CASCADE`, antes de `team` y `tournament`, para aislar cada test y reiniciar los ids.

## Alternativas

- **Decisión:** Cómo validar desde `match` el torneo y la pertenencia de los equipos.
  - **Opción elegida:** Reutilizar `TournamentApi` y agregar `TeamApi`, implementada por `TeamService`.
  - **Opciones descartadas:** usar repositories, services o entidades de otras features directamente desde `MatchService`, o duplicar esas consultas y sus errores en `match`.
  - **Motivo:** las interfaces exponen solo las operaciones necesarias, reutilizan los mensajes y respuestas 404, y respetan la regla de que una feature usa de otra únicamente su subpaquete `api`.

- **Decisión:** Cómo representar las relaciones de un partido con el torneo y los equipos.
  - **Opción elegida:** Mantener `tournamentId`, `homeTeamId` y `awayTeamId` como campos escalares en `Match` y las claves foráneas en PostgreSQL.
  - **Opciones descartadas:** asociaciones JPA `@ManyToOne` a `Tournament` y `Team`, o relaciones solo en Java sin claves foráneas.
  - **Motivo:** las claves escalares evitan que `match` dependa del modelo interno de otras features, mientras la base garantiza la integridad referencial.

- **Decisión:** Dónde validar que local y visitante sean distintos para responder 400.
  - **Opción elegida:** Bean Validation en `MatchRequest`, mediante `isTeamSelectionValid()` con `@AssertTrue`.
  - **Opciones descartadas:** lanzar una `BusinessRuleException`, que respondería 409, o agregar al handler global una excepción y un método específicos para esta regla.
  - **Motivo:** E6 exige 400 y un `ProblemDetail`; esta opción reutiliza el manejo de validación ya implementado, informa la regla en `errors.teamSelectionValid` y mantiene el controller sin lógica.

- **Decisión:** Cómo detectar y prevenir partidos repetidos.
  - **Opción elegida:** Consulta previa con Query by Example en `MatchRepository` y restricción única compuesta `(tournament_id, home_team_id, away_team_id, match_date)` en PostgreSQL.
  - **Opciones descartadas:** una consulta derivada con cuatro parámetros sueltos, validar solo en memoria o confiar únicamente en la restricción de la base.
  - **Motivo:** la consulta permite responder el 409 de E9 con una excepción de negocio sin superar el máximo de tres parámetros por método, y la restricción compuesta preserva la unicidad ante altas concurrentes.

- **Decisión:** Cómo garantizar el orden del listado.
  - **Opción elegida:** Consulta derivada `findAllByTournamentIdOrderByDateAscIdAsc(...)` en el repository.
  - **Opciones descartadas:** ordenar en memoria en el service o confiar en el orden predeterminado de una consulta sin `OrderBy`.
  - **Motivo:** la consulta expresa el filtro por torneo y los dos criterios de orden exigidos por E2 directamente en el acceso a datos.
