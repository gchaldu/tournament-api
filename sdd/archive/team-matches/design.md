---
id: team-matches
status: approved
---

# Consulta de los partidos de un equipo

## Resumen

Se extiende `match` con el flujo `TeamMatchController` → `MatchService` → `MatchRepository` para consultar `GET /api/v1/tournaments/{tournamentId}/teams/{teamId}/matches`. El service valida primero el torneo y después la pertenencia del equipo mediante las APIs existentes; el repository filtra los partidos donde el equipo es local o visitante y los ordena por fecha e id. El mapper existente convierte el resultado al `MatchResponse` ya usado por el listado del torneo, sin cambios de persistencia ni del handler global.

## Endpoints

| Método | Ruta | Recibe | Devuelve |
|--------|------|--------|----------|
| GET | `/api/v1/tournaments/{tournamentId}/teams/{teamId}/matches` | `tournamentId: Long` y `teamId: Long` por ruta | `List<MatchResponse>` |

## Modelo de datos

- Sin elementos.

## Clases por capa

### `match.controller`

- `TeamMatchController`: controller nuevo anotado con `@RestController` y `@RequestMapping("/api/v1/tournaments/{tournamentId}/teams")`.
  - `listTeamMatches(...)`, anotado con `@GetMapping("/{teamId}/matches")`, recibe `tournamentId` y `teamId` por ruta, delega en `MatchService.listTeamMatches(...)` y responde 200 con la lista devuelta.
  - No recibe body, no atrapa excepciones, no accede al repository y no modifica las rutas existentes de `MatchController`.

### `match.service`

- `MatchService`: suma `listTeamMatches(Long tournamentId, Long teamId)` dentro de una transacción de solo lectura.
  - Ejecuta primero `TournamentApi.validateTournamentExists(tournamentId)`; por eso un torneo inexistente produce el 404 de E23 antes de validar el equipo o consultar partidos.
  - Ejecuta después `TeamApi.validateTeamExistsInTournament(teamId, tournamentId)`. La misma validación cubre el equipo inexistente de E24 y el equipo de otro torneo de E25 con la `TeamNotFoundException` y el mensaje ya usados por el alta.
  - Obtiene los partidos mediante la nueva consulta del repository y los convierte con `MatchMapper.toResponse(...)`. La condición de local o visitante y el filtro por torneo cubren E20; el orden de la consulta cubre E21.
  - Si la consulta no devuelve filas, el mapeo produce directamente una lista vacía y el controller responde 200, cubriendo E22 sin fabricar un error ni un caso especial.

### `match.repository`

- `MatchRepository`: suma `findAllByTournamentIdAndTeamIdOrderByDateAscIdAsc(Long tournamentId, Long teamId)` con una consulta JPQL explícita mediante `@Query` y parámetros nombrados.
  - La condición es `m.tournamentId = :tournamentId AND (m.homeTeamId = :teamId OR m.awayTeamId = :teamId)`, de modo que el filtro del torneo se aplica tanto a los partidos como local como a los partidos como visitante.
  - El orden es `m.date ASC, m.id ASC`, igual que `findAllByTournamentIdOrderByDateAscIdAsc(...)`.
  - La consulta se ejecuta en PostgreSQL y devuelve entidades `Match`; el service conserva la conversión a DTO. Los métodos existentes no cambian.

### `match.dto`

- `MatchResponse`: se reutiliza sin cambios. Mantiene exactamente `Long id`, `Long tournamentId`, `Long homeTeamId`, `Long awayTeamId`, `Integer homeGoals`, `Integer awayGoals` y `LocalDate date`, por lo que la respuesta tiene los mismos datos que el listado de partidos del torneo exigido por E20.

### `match.mapper`

- `MatchMapper`: se reutiliza `toResponse(Match)` sin cambios. No se agregan reglas de filtro, validación u orden al mapper.

### `tournament.api`

- `TournamentApi`: se reutiliza `validateTournamentExists(...)` sin cambios. Conserva `TournamentNotFoundException`, el 404 y el mensaje `No existe el torneo con id <id>` de E23.

### `team.api`

- `TeamApi`: se reutiliza `validateTeamExistsInTournament(...)` sin agregar métodos. Su implementación actual en `TeamService` consulta `existsByIdAndTournamentId(...)` y lanza `TeamNotFoundException` tanto si el id no existe como si pertenece a otro torneo.
- `TeamNotFoundException`: se reutiliza sin cambios y conserva el mensaje `No existe el equipo con id <teamId> en el torneo con id <tournamentId>` de E24 y E25.

### `shared.error`

- `GlobalExceptionHandler`: se reutiliza sin cambios. Las excepciones existentes extienden `NotFoundException`, por lo que el handler produce los `ProblemDetail` 404 sin conocer el nuevo endpoint ni agregar métodos específicos.

### `match` (tests)

- `MatchScenarioTests`: suma E20 a E25 con la aplicación completa, `MockMvc`, Testcontainers y las clases reales. Los torneos, equipos y partidos iniciales se crean mediante los endpoints existentes, y la consulta se ejecuta mediante la nueva ruta.
- E20 comprueba la lista completa y todos los campos de los partidos como local y visitante, además de las exclusiones. E21 comprueba la secuencia de ids 2, 3 y 1; E22 verifica un array vacío; E23, E24 y E25 verifican el status, el tipo `application/problem+json` y el `detail` exacto.
- No se agregan mocks, otra clase `ScenarioTests` ni cambios en `clean.sql`, porque no se crean tablas.

## Alternativas

- **Decisión:** Dónde ubicar el endpoint anidado por torneo y equipo.
  - **Opción elegida:** Crear `TeamMatchController` dentro de `match.controller`, manteniendo intacta la ruta base de `MatchController`.
  - **Opciones descartadas:** agregar el endpoint a `TeamController`, que haría que `team` dependiera de `match` mientras `match` ya depende de `team`, o cambiar la ruta base y todas las anotaciones de `MatchController` para admitir dos jerarquías.
  - **Motivo:** la consulta pertenece a la feature `match`; el controller específico evita una dependencia circular y mantiene sin cambios los endpoints existentes.

- **Decisión:** Cómo filtrar por participación del equipo y garantizar el orden.
  - **Opción elegida:** Consulta JPQL con el torneo fuera de la disyunción, `AND (homeTeamId = :teamId OR awayTeamId = :teamId)`, y `ORDER BY date, id` ascendente.
  - **Opciones descartadas:** una consulta derivada con `Or` sin paréntesis explícitos y cuatro parámetros para repetir el torneo, reutilizar el listado completo y filtrar u ordenar en memoria, o confiar en el orden predeterminado de PostgreSQL.
  - **Motivo:** la condición explícita evita incluir partidos como visitante de otros torneos, usa solo dos parámetros y expresa el filtro y el orden de E20 y E21 directamente en el acceso a datos.

- **Decisión:** Qué DTO devolver.
  - **Opción elegida:** Reutilizar `MatchResponse` y `MatchMapper.toResponse(...)`.
  - **Opciones descartadas:** crear un `TeamMatchResponse` con los mismos campos o exponer `MatchSummary`, que omite id, torneo y fecha porque fue diseñado para las estadísticas de `standings`.
  - **Motivo:** el issue exige exactamente los datos del listado de partidos del torneo; reutilizar su DTO evita contratos duplicados y garantiza que ambas consultas expongan la misma representación.

- **Decisión:** Cómo validar el torneo y la pertenencia del equipo.
  - **Opción elegida:** Invocar `TournamentApi` y `TeamApi` en ese orden antes de consultar el repository.
  - **Opciones descartadas:** acceder a los repositories de otras features, deducir la existencia del equipo a partir de sus partidos o crear excepciones nuevas para este endpoint.
  - **Motivo:** las APIs ya encapsulan las reglas y los mensajes exigidos por E23, E24 y E25; además, un equipo válido sin partidos debe llegar a la consulta y responder una lista vacía, no un 404.
