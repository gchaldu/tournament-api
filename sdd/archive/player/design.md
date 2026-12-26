---
id: player
status: approved
---

# Registro y consulta de jugadores de un equipo

## Resumen

Se crea la feature `player` con el flujo `PlayerController` → `PlayerService` → `PlayerRepository`. `PlayerService` valida el torneo mediante `TournamentApi` y la pertenencia del equipo mediante `TeamApi`; `PlayerMapper` convierte entre la entidad y los DTOs, y `PlayerRequest` valida nombre y número de camiseta, este último con un constraint genérico nuevo en `shared.validation`. Flyway crea la tabla `player` con su relación a `team` y la unicidad del número por equipo; el handler global existente responde los errores sin cambios.

## Endpoints

| Método | Ruta | Recibe | Devuelve |
|--------|------|--------|----------|
| POST | `/api/v1/tournaments/{tournamentId}/teams/{teamId}/players` | `tournamentId: Long` y `teamId: Long` por ruta, y `PlayerRequest` en el body | `PlayerResponse` |
| GET | `/api/v1/tournaments/{tournamentId}/teams/{teamId}/players` | `tournamentId: Long` y `teamId: Long` por ruta | `List<PlayerResponse>` |

## Modelo de datos

- **Tabla:** `player`.
  - **Columnas:**
    - `id BIGINT`: clave primaria generada por identidad; se expone como `Long`.
    - `name VARCHAR(100) NOT NULL`: nombre del jugador; se puede repetir.
    - `shirt_number INTEGER NOT NULL`: número de camiseta del jugador; se expone como `Integer`.
    - `team_id BIGINT NOT NULL`: clave foránea a `team(id)`; se expone como `Long`.
  - **Restricciones:** `uk_player_team_shirt_number UNIQUE (team_id, shirt_number)` impide repetir el número dentro del mismo equipo y lo permite en equipos distintos; `ck_player_shirt_number CHECK (shirt_number BETWEEN 1 AND 99)` refuerza el rango del número en la base.
- **Migración:** `V4__create_player.sql`.

## Clases por capa

### `player.controller`

- `PlayerController`: controller nuevo anotado con `@RestController` y `@RequestMapping("/api/v1/tournaments/{tournamentId}/teams/{teamId}/players")`.
  - `createPlayer(...)`, anotado con `@PostMapping`, recibe `tournamentId` y `teamId` por ruta y el body con `@Valid`, delega en `PlayerService.createPlayer(...)` y responde 201 con el `PlayerResponse` devuelto (E1, E7, E9).
  - `listPlayers(...)`, anotado con `@GetMapping`, recibe `tournamentId` y `teamId` por ruta, delega en `PlayerService.listPlayers(...)` y responde 200 con la lista devuelta (E10, E11).
  - No atrapa excepciones, no accede al repository y no recibe el equipo en el body.

### `player.service`

- `PlayerService`: service nuevo que coordina las transacciones y usa `PlayerRepository`, `PlayerMapper`, `TournamentApi` y `TeamApi`.
  - `createPlayer(Long tournamentId, Long teamId, PlayerRequest request)` dentro de una transacción de escritura.
    - Ejecuta primero `TournamentApi.validateTournamentExists(tournamentId)`; un torneo inexistente produce el 404 de E12 antes de validar el equipo.
    - Ejecuta después `TeamApi.validateTeamExistsInTournament(teamId, tournamentId)`; la misma validación cubre el equipo inexistente de E14 y el equipo de otro torneo de E15 con el 404 y el mensaje ya usados por el alta de partidos.
    - Convierte el request en la entidad `Player` con `PlayerMapper.toEntity(request, teamId)` y rechaza un número de camiseta ya usado en el equipo con `PlayerRepository.existsByTeamIdAndShirtNumber(teamId, player.getShirtNumber())`, lanzando `PlayerShirtNumberAlreadyExistsException` para el 409 de E8.
    - Guarda la entidad y devuelve `PlayerMapper.toResponse(...)`; el nombre repetido no se controla, por lo que E7 se registra.
  - `listPlayers(Long tournamentId, Long teamId)` dentro de una transacción de solo lectura.
    - Valida primero el torneo y luego el equipo con las mismas APIs; cubre los 404 de E13, E16 y E17.
    - Obtiene los jugadores del equipo con `PlayerRepository.findAllByTeamIdOrderByShirtNumberAsc(teamId)` y los convierte con `PlayerMapper.toResponse(...)`; cubre el filtro y el orden de E10.
    - Si la consulta no devuelve filas, el mapeo produce una lista vacía y el controller responde 200, cubriendo E11 sin un caso especial.

### `player.repository`

- `PlayerRepository`: interfaz nueva que extiende `JpaRepository<Player, Long>`.
  - `existsByTeamIdAndShirtNumber(Long teamId, Integer shirtNumber)` verifica la unicidad del número dentro del equipo para E8.
  - `findAllByTeamIdOrderByShirtNumberAsc(Long teamId)` obtiene el listado filtrado por equipo y ordenado por número ascendente para E10 y E11.

### `player.model`

- `Player`: entidad JPA nueva mapeada a `player`, con `Long id`, `String name`, `Integer shirtNumber` y `Long teamId`. El id se genera con la estrategia de identidad de la base, `shirtNumber` se mapea a `shirt_number`, `name` tiene longitud máxima 100 y la relación con el equipo se conserva como clave escalar, sin depender de la entidad `Team`.

### `player.dto`

- `PlayerRequest`: record nuevo con `String name` y `JsonNode shirtNumber`, sin id ni `teamId`, porque el equipo llega por la ruta.
  - `name` lleva `@NotBlank(message = "El nombre no debe estar vacío")` y `@Size(max = 100, message = "El nombre no debe superar los 100 caracteres")`.
  - `shirtNumber` lleva `@IntegerInRange(min = 1, max = 99)` con `requiredMessage = "El número de camiseta es obligatorio"`, `integerMessage = "El número de camiseta debe ser un número entero"` y `rangeMessage = "El número de camiseta debe estar entre 1 y 99"`.
  - Ambas restricciones se evalúan de forma independiente, así una solicitud con nombre y número inválidos produce una entrada para `name` y otra para `shirtNumber` en `errors` (E2, E3, E4, E5, E6).
- `PlayerResponse`: record nuevo con `Long id`, `String name`, `Integer shirtNumber` y `Long teamId`, usado por el alta y por el listado (E1, E7, E9, E10).

### `player.mapper`

- `PlayerMapper`: componente nuevo con `toEntity(PlayerRequest, Long teamId)` y `toResponse(Player)`.
  - `toEntity` copia `name`, convierte `shirtNumber` ya validado a `Integer` y asigna `teamId`; no valida ni aplica reglas de negocio.
  - `toResponse` arma el `PlayerResponse` con `id`, `name`, `shirtNumber` y `teamId`.

### `player.exception`

- `PlayerShirtNumberAlreadyExistsException`: excepción nueva que extiende `BusinessRuleException` y construye el mensaje `El equipo con id <teamId> ya tiene un jugador con el número <shirtNumber>`. El handler global existente la convierte en el `ProblemDetail` 409 de E8.

### `shared.validation`

- `IntegerInRange`: anotación de constraint transversal nueva para valores JSON obligatorios, enteros y dentro de un rango inclusivo configurable con `min` y `max`. Declara los mensajes configurables de obligatoriedad, tipo entero y rango.
- `IntegerInRangeValidator`: implementa `ConstraintValidator<IntegerInRange, JsonNode>`. Trata un valor ausente o `null` JSON con el mensaje de obligatoriedad; un decimal, texto, booleano u otro valor no entero con el mensaje de tipo entero; y un entero fuera del rango o no representable como `int` con el mensaje de rango. Genera como máximo una violación por campo y no conoce el dominio de jugadores.
- La anotación permite que `PlayerRequest` conserve el valor crudo hasta Bean Validation y reporte `name` y `shirtNumber` juntos cuando ambos son inválidos (E2, E3, E5).

### `tournament.api`

- `TournamentApi`: se reutiliza `validateTournamentExists(Long id)` sin cambios. Conserva `TournamentNotFoundException`, el 404 y el mensaje `No existe el torneo con id <id>` de E12 y E13.

### `team.api`

- `TeamApi`: se reutiliza `validateTeamExistsInTournament(Long id, Long tournamentId)` sin cambios. Su implementación actual en `TeamService` consulta `existsByIdAndTournamentId(...)` y lanza `TeamNotFoundException`, cuyo mensaje es `No existe el equipo con id <teamId> en el torneo con id <tournamentId>`, para E14, E15, E16 y E17.

### `shared.error`

- `GlobalExceptionHandler`: se reutiliza sin cambios. Las violaciones de Bean Validation producen el 400 con `detail` `La solicitud contiene datos inválidos` y la propiedad `errors`; `PlayerShirtNumberAlreadyExistsException` produce 409 por extender `BusinessRuleException`; `TournamentNotFoundException` y `TeamNotFoundException` producen 404 por extender `NotFoundException`.

### `player` (tests)

- `PlayerScenarioTests`: prueba E1 a E17 con la aplicación completa, `MockMvc`, Testcontainers y las clases reales. Vive directamente en el paquete de la feature, usa `@Sql("/db/clean.sql")` y arma los torneos, equipos y jugadores iniciales mediante los endpoints, con `@Autowired` en los campos.
- E1 verifica el 201 con todos los campos del jugador y que se persistió un único jugador; E7 y E9 verifican que el nombre y el número se pueden repetir; E8 verifica el 409 y el `detail` exacto sin persistir al nuevo jugador.
- E2 a E6 verifican el 400, el tipo `application/problem+json` y las entradas de `errors`; E2 y E3 esperan las dos entradas juntas, y E5 envía el número `10.5` como JSON crudo.
- E10 verifica la lista completa en orden por número y la exclusión de los jugadores de otros equipos; E11 verifica la lista vacía.
- E12 a E17 verifican el 404, el tipo `application/problem+json` y el `detail` exacto de torneo o equipo inexistente o de otro torneo.
- El script `src/test/resources/db/clean.sql` incorpora `player` al `TRUNCATE ... RESTART IDENTITY CASCADE`, antes de `team` y `tournament`, para aislar cada test y reiniciar los ids.

## Alternativas

- **Decisión:** Dónde ubicar los endpoints de jugadores y cómo validar el torneo y el equipo.
  - **Opción elegida:** Crear la feature `player` con `PlayerController` en la ruta anidada `/api/v1/tournaments/{tournamentId}/teams/{teamId}/players` y usar `TournamentApi` y `TeamApi`.
  - **Opciones descartadas:** agregar los endpoints a `TeamController`, lo que haría que `team` dependiera de `player` mientras `player` ya depende de `team`, o acceder a repositories o services de otras features.
  - **Motivo:** mantiene una feature por recurso sin dependencias circulares y reutiliza los 404 y los mensajes ya existentes.

- **Decisión:** Cómo representar la pertenencia del jugador a un equipo.
  - **Opción elegida:** Mantener `teamId` como campo escalar en `Player` y la clave foránea en PostgreSQL.
  - **Opciones descartadas:** una asociación JPA `@ManyToOne` a la entidad `Team`, o una relación solo en Java sin clave foránea.
  - **Motivo:** la clave escalar evita que `player` dependa del modelo interno de `team`, mientras la base garantiza la integridad referencial.

- **Decisión:** Cómo validar el número de camiseta y reportar un error por campo.
  - **Opción elegida:** Recibir `shirtNumber` como `JsonNode` y validarlo con `@IntegerInRange` en `shared.validation`.
  - **Opciones descartadas:** usar `Integer` con `@NotNull`, `@Min` y `@Max`, o validar manualmente en el controller o en el service.
  - **Motivo:** la deserialización a `Integer` interrumpe el pedido ante un decimal o un texto y no permite reunir las entradas de `errors` de `name` y `shirtNumber` ni distinguir el formato inválido; el constraint genérico reutiliza el 400 y la propiedad `errors` del handler global sin acoplarlo a `player`.

- **Decisión:** Cómo garantizar la unicidad del número dentro del mismo equipo.
  - **Opción elegida:** Consulta previa en `PlayerService` y restricción única compuesta `(team_id, shirt_number)` en PostgreSQL.
  - **Opciones descartadas:** validar solo en memoria, usar una restricción única global sobre `shirt_number`, o confiar únicamente en la consulta previa.
  - **Motivo:** la consulta permite responder el 409 de E8 con una excepción de negocio, y la restricción compuesta preserva el alcance por equipo y evita duplicados ante altas concurrentes.

- **Decisión:** Cómo garantizar el orden del listado.
  - **Opción elegida:** Consulta derivada `findAllByTeamIdOrderByShirtNumberAsc(...)` en el repository.
  - **Opciones descartadas:** ordenar en memoria en el service o confiar en el orden predeterminado de una consulta sin `OrderBy`.
  - **Motivo:** la consulta expresa el filtro por equipo y el orden exigido por E10 directamente en el acceso a datos; al ser único el número dentro del equipo no hace falta un criterio de desempate.
