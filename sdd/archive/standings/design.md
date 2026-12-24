---
id: standings
status: approved
---

# Tabla de posiciones del torneo

## Resumen

Se crea la feature de consulta `standings` con el flujo `StandingsController` → `StandingsService`, sin repository ni tablas propias. El service valida el torneo con `TournamentApi`, obtiene todos sus equipos mediante `TeamQueryApi` y sus partidos mediante `MatchApi`, acumula los resultados en objetos `Standing` y los ordena antes de convertirlos con `StandingsMapper`. Las features `team` y `match` exponen records propios de API para no compartir entidades ni DTOs de sus controllers.

## Endpoints

| Método | Ruta | Recibe | Devuelve |
|--------|------|--------|----------|
| GET | `/api/v1/tournaments/{tournamentId}/standings` | `tournamentId: Long` por ruta | `List<StandingResponse>` |

## Modelo de datos

- Sin elementos.

## Clases por capa

### `standings.controller`

- `StandingsController`: atiende `GET /api/v1/tournaments/{tournamentId}/standings`, delega en `StandingsService.getStandings(...)` y responde 200 con la lista devuelta. No recibe body, no contiene reglas de cálculo y no atrapa excepciones.

### `standings.service`

- `StandingsService`: coordina la consulta dentro de una transacción de solo lectura y depende de `TournamentApi`, `TeamQueryApi`, `MatchApi` y `StandingsMapper`.
  - `getStandings`: primero ejecuta `validateTournamentExists(tournamentId)`; por eso un id inexistente produce el 404 de E5 antes de consultar equipos o partidos.
  - Crea un `Standing` por cada `TeamSummary` recibido, incluso si no hay partidos, y los indexa por id de equipo. Así cubre los valores en cero de E6 y la lista vacía de E7.
  - Recorre únicamente los `MatchSummary` del torneo solicitado y registra cada resultado dos veces: para el local con `homeGoals` como goles a favor y `awayGoals` como goles en contra, y para el visitante con los valores invertidos. Esto cubre el cálculo y el aislamiento entre torneos de E1 y E4.
  - Ordena por puntos descendente, diferencia de gol descendente, goles a favor descendente e id de equipo ascendente, y convierte cada `Standing` a `StandingResponse`. El comparador completo cubre E1, E2, E3 y E6.
  - Un torneo sin equipos produce una lista vacía; no fabrica filas a partir de partidos de otros torneos.

### `standings.model`

- `Standing`: clase de dominio mutable, no una entidad JPA, con `Long teamId`, `String teamName` y contadores enteros para partidos jugados, victorias, empates, derrotas, goles a favor y goles en contra.
  - Empieza con todos los contadores en cero.
  - `recordMatch(int goalsFor, int goalsAgainst)` incrementa los partidos jugados y los goles, y registra victoria, empate o derrota según la comparación de ambos valores.
  - Calcula la diferencia de gol como goles a favor menos goles en contra, y los puntos como `wins * 3 + draws`; las constantes de puntuación viven en esta clase.
  - Expone los valores necesarios para ordenar y mapear, sin acceder a repositories ni DTOs.

### `standings.dto`

- `StandingResponse`: record con `Long teamId`, `String teamName`, `Integer matchesPlayed`, `Integer wins`, `Integer draws`, `Integer losses`, `Integer goalsFor`, `Integer goalsAgainst`, `Integer goalDifference` e `Integer points`. No incluye `position`, `tournamentId` ni datos de partidos individuales; la posición es el orden dentro de la lista y el torneo ya está en la ruta.

### `standings.mapper`

- `StandingsMapper`: componente con `toResponse(Standing)`, que copia los datos del objeto de dominio al record de salida sin calcular resultados ni decidir el orden.

### `team.api`

- `TeamQueryApi`: interfaz de lectura con `List<TeamSummary> listTeamSummaries(Long tournamentId)`, separada de la `TeamApi` de validación que ya usa `match`.
- `TeamSummary`: record propio de API con `Long id` y `String name`; no expone `Team`, `TeamResponse` ni `tournamentId`, que el consumidor ya conoce.

### `team.service`

- `TeamService`: se modifica para implementar también `TeamQueryApi`. `listTeamSummaries` reutiliza `TeamRepository.findAllByTournamentIdOrderByIdAsc(...)`, convierte las entidades con `TeamMapper.toSummary(...)` y mantiene una transacción de solo lectura. La validación del torneo queda a cargo de `StandingsService`, como ya ocurre con la validación de equipos invocada desde `MatchService`; las operaciones HTTP existentes no cambian.

### `team.mapper`

- `TeamMapper`: suma `toSummary(Team)` para convertir la entidad al record de API. Sus conversiones actuales no cambian.

### `match.api`

- `MatchApi`: interfaz con `List<MatchSummary> listMatchSummaries(Long tournamentId)`, el único contrato de lectura que `standings` necesita de `match`.
- `MatchSummary`: record propio de API con `Long homeTeamId`, `Long awayTeamId`, `Integer homeGoals` e `Integer awayGoals`. Omite id, torneo y fecha porque no intervienen en las estadísticas.

### `match.service`

- `MatchService`: se modifica para implementar `MatchApi`. `listMatchSummaries` reutiliza `MatchRepository.findAllByTournamentIdOrderByDateAscIdAsc(...)` para conservar el filtro por torneo, convierte los resultados con `MatchMapper.toSummary(...)` y usa una transacción de solo lectura. La fecha y el orden de esta consulta no alteran la suma; el alta y el listado HTTP existentes no cambian.

### `match.mapper`

- `MatchMapper`: suma `toSummary(Match)` para copiar únicamente equipos y goles al record de API, sin reglas de negocio.

### `tournament.api`

- `TournamentApi`: se reutiliza sin cambios. Su `validateTournamentExists(...)` conserva la `TournamentNotFoundException` existente, el mensaje `No existe el torneo con id <id>` y el 404 del handler global.

### `standings` (tests)

- `StandingsScenarioTests`: prueba E1 a E7 con la aplicación completa, `MockMvc`, Testcontainers y las clases reales. Vive directamente en el paquete `standings`, usa `@Sql("/db/clean.sql")` y arma torneos, equipos y partidos mediante los endpoints existentes antes de solicitar la tabla. No requiere mocks, repositories de `standings` ni cambios en `clean.sql`, porque la feature no crea tablas.

## Alternativas

- **Decisión:** De dónde obtener los datos y dónde calcular la tabla.
  - **Opción elegida:** Obtener equipos y partidos por las APIs de sus features y acumular en memoria dentro de `standings`.
  - **Opciones descartadas:** una consulta SQL con agregaciones y joins sobre `team` y `match`, o acceder directamente a `TeamRepository` y `MatchRepository`.
  - **Motivo:** la constitución exige que una feature que solo reúne datos de otras no tenga repository y use sus APIs. La agregación en memoria mantiene el filtro por torneo y las reglas de negocio en el service y el modelo de `standings`.

- **Decisión:** Cómo exponer los equipos sin ampliar innecesariamente la API que ya consume `match`.
  - **Opción elegida:** Crear `TeamQueryApi` para la lectura y conservar `TeamApi` solo con la validación de existencia y pertenencia.
  - **Opciones descartadas:** agregar `listTeamSummaries` a `TeamApi`, devolver `TeamResponse` o inyectar `TeamService` directamente.
  - **Motivo:** las interfaces por rol evitan que `match` dependa de un método que no usa, y los records propios de API preservan el aislamiento entre features.

- **Decisión:** Cómo representar las estadísticas mientras se recorren los partidos.
  - **Opción elegida:** Una clase mutable de dominio `Standing`, una por equipo, con contadores y métodos de cálculo.
  - **Opciones descartadas:** reemplazar repetidamente records inmutables en un mapa, acumular todos los contadores en variables del service o persistir una tabla de posiciones.
  - **Motivo:** el objeto concentra la actualización de ambos equipos y las fórmulas de puntos y diferencia de gol; el service queda como coordinador y no se introduce persistencia derivada que pueda quedar desactualizada.

- **Decisión:** Cómo nombrar el id y el nombre del equipo en cada fila JSON.
  - **Opción elegida:** `teamId` y `teamName` en `StandingResponse`.
  - **Opciones descartadas:** `id` y `name`, o anidar un objeto `team` dentro de cada fila.
  - **Motivo:** los nombres explícitos identifican al titular de las estadísticas sin agregar una estructura anidada; la lista sigue siendo directa y la posición se deduce del orden.

- **Decisión:** Dónde ubicar el endpoint de consulta.
  - **Opción elegida:** Ruta anidada `/api/v1/tournaments/{tournamentId}/standings`.
  - **Opciones descartadas:** `/api/v1/standings?tournamentId=...` o incluir la tabla dentro de `GET /api/v1/tournaments/{id}`.
  - **Motivo:** sigue el patrón de los recursos de equipos y partidos, deja claro el alcance del cálculo y no cambia la respuesta existente de torneos.
