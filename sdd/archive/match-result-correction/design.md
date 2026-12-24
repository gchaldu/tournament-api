---
id: match-result-correction
status: approved
---

# Corrección del resultado de un partido

## Resumen

Se extiende `match` con `PATCH /api/v1/tournaments/{tournamentId}/matches/{matchId}` y el flujo `MatchController` → `MatchService` → `MatchRepository`. El service valida primero el torneo, busca el partido dentro de ese torneo y actualiza únicamente sus goles mediante `MatchMapper`; responde con el `MatchResponse` existente. Un request específico valida ambos goles de forma independiente, la tabla `match` conserva solo el último resultado y `standings` sigue calculando sus filas al consultar, por lo que usa la corrección sin persistir estadísticas derivadas.

## Endpoints

| Método | Ruta | Recibe | Devuelve |
|--------|------|--------|----------|
| PATCH | `/api/v1/tournaments/{tournamentId}/matches/{matchId}` | `tournamentId: Long` y `matchId: Long` por ruta, y `MatchResultCorrectionRequest` en el body | `MatchResponse` |

## Modelo de datos

- Sin elementos.

## Clases por capa

### `match.controller`

- `MatchController`: suma `correctMatchResult(...)`, anotado con `@PatchMapping("/{matchId}")`. Recibe los dos ids por ruta y el body con `@Valid`, delega en `MatchService.correctMatchResult(...)` y responde 200 con el `MatchResponse` devuelto. No recibe campos de torneo, equipos o fecha en el body, no atrapa excepciones y no accede al repository.

### `match.service`

- `MatchService`: suma `correctMatchResult(Long tournamentId, Long matchId, MatchResultCorrectionRequest request)` dentro de una transacción de escritura.
  - Ejecuta primero `TournamentApi.validateTournamentExists(tournamentId)`, de modo que un torneo inexistente produce el 404 de E15 antes de buscar el partido.
  - Busca con `MatchRepository.findByIdAndTournamentId(matchId, tournamentId)`. Si no hay resultado, lanza `MatchNotFoundException`; la misma consulta y la misma excepción cubren el partido inexistente de E16 y el partido de otro torneo de E17, sin revelar su ubicación real.
  - Aplica `MatchMapper.updateResult(...)` sobre la entidad administrada y devuelve `MatchMapper.toResponse(...)`. JPA sincroniza los cambios al confirmar la transacción; no hace falta una consulta de actualización ni una segunda entidad.
  - Solo se modifican `homeGoals` y `awayGoals`. `id`, `tournamentId`, `homeTeamId`, `awayTeamId` y `date` permanecen intactos y se devuelven con los goles corregidos, cubriendo E11.
  - La entidad existente se actualiza en cada llamada, sin insertar otro partido ni guardar versiones anteriores; esto cubre E18.

### `match.repository`

- `MatchRepository`: suma `Optional<Match> findByIdAndTournamentId(Long id, Long tournamentId)`. La consulta derivada filtra simultáneamente por id y torneo, y devuelve la entidad administrada que el service necesita. Los métodos de alta, listado y `MatchApi` se conservan sin cambios.

### `match.model`

- `Match`: se reutiliza sin cambios de mapeo ni de esquema. Los setters existentes de `homeGoals` y `awayGoals` permiten la corrección; no se agregan columnas de historial ni setters nuevos para los datos que deben permanecer inmutables en esta operación.

### `match.dto`

- `MatchResultCorrectionRequest`: record nuevo con únicamente `JsonNode homeGoals` y `JsonNode awayGoals`.
  - Cada componente lleva `@NonNegativeInteger`, con mensajes propios para el equipo local o visitante.
  - La validación trata como obligatorios tanto un campo ausente como un `null` JSON: usa `Los goles del equipo local son obligatorios` o `Los goles del equipo visitante son obligatorios`, según corresponda.
  - Un número decimal, un texto, un booleano u otro valor que no sea un número entero usa `Los goles del equipo local deben ser un número entero` o `Los goles del equipo visitante deben ser un número entero`.
  - Un entero negativo usa `Los goles del equipo local no pueden ser negativos` o `Los goles del equipo visitante no pueden ser negativos`.
  - El cero y los enteros positivos representables por el modelo actual son válidos. Las dos restricciones se evalúan de manera independiente, así una solicitud con ambos campos inválidos produce una entrada para cada uno y no llega al service.
- `MatchResponse`: se reutiliza sin cambios. Mantiene exactamente `id`, `tournamentId`, `homeTeamId`, `awayTeamId`, `homeGoals`, `awayGoals` y `date`, igual que en el alta.

### `shared.validation`

- `NonNegativeInteger`: anotación de constraint transversal nueva para valores JSON obligatorios, enteros y mayores o iguales que cero. Declara los tres mensajes configurables: obligatoriedad, tipo entero y valor no negativo.
- `NonNegativeIntegerValidator`: implementa `ConstraintValidator<NonNegativeInteger, JsonNode>`. Interpreta el nodo sin detener la deserialización del otro campo y selecciona el mensaje correspondiente mediante el contexto de la violación. Genera como máximo una violación por campo.
- Estos componentes viven en `shared.validation` porque resuelven validación de formato JSON y no conocen partidos, torneos ni repositories. Los textos específicos del dominio quedan en `MatchResultCorrectionRequest`.

### `match.mapper`

- `MatchMapper`: suma `updateResult(Match match, MatchResultCorrectionRequest request)`, que convierte los dos nodos ya validados a enteros y copia solo esos valores a la entidad. No cambia ningún otro campo ni contiene reglas de negocio. `toResponse(...)` y `toSummary(...)` se reutilizan sin cambios.

### `match.exception`

- `MatchNotFoundException`: extiende `NotFoundException` y recibe `matchId` y `tournamentId`. Construye el mensaje `No existe el partido con id <matchId> en el torneo con id <tournamentId>`. El handler global existente responde 404 mediante la excepción base, sin un método específico para esta clase.

### `tournament.api`

- `TournamentApi`: se reutiliza sin cambios. Su validación conserva `TournamentNotFoundException`, el mensaje `No existe el torneo con id <id>` y el 404 existente.

### `shared.error`

- `GlobalExceptionHandler`: se reutiliza sin cambios. Las violaciones de Bean Validation llegan como `MethodArgumentNotValidException` y producen el 400 con `detail` igual a `La solicitud contiene datos inválidos` y la propiedad `errors`; `MatchNotFoundException` y `TournamentNotFoundException` producen sus 404 mediante `NotFoundException`. Como la validación ocurre antes de entrar al service, una corrección inválida no modifica el partido.

### `match.api`

- `MatchApi` y `MatchSummary`: se reutilizan sin cambios. `listMatchSummaries(...)` lee los goles actuales de los partidos del torneo, incluidos los corregidos, y no expone resultados históricos porque no existen.

### `standings.service`

- `StandingsService`: se reutiliza sin cambios. Cada consulta vuelve a obtener los `MatchSummary` y recalcula partidos jugados, victorias, empates, derrotas, goles, diferencia de gol y puntos. Por eso la corrección reemplaza al resultado anterior en E19 y no requiere eventos, invalidación de caché ni una tabla de posiciones persistida.

### `match` (tests)

- `MatchScenarioTests`: suma E11 a E18 con la aplicación completa, `MockMvc`, Testcontainers y las clases reales. Los torneos, equipos y partidos iniciales se crean mediante los endpoints existentes; la corrección se ejecuta con el nuevo endpoint y el estado posterior se comprueba mediante el listado cuando el escenario exige que el partido no cambie o que solo conserve la última corrección.
- E12 usa un body sin los dos campos; E13 usa dos enteros negativos y E14 envía JSON crudo con `homeGoals` en `1.5` y `awayGoals` en `"dos"` para verificar que ambos errores llegan juntos. No se agregan mocks ni otra clase `ScenarioTests`, y `clean.sql` no cambia.

### `standings` (tests)

- `StandingsScenarioTests`: suma E19 reutilizando sus helpers para crear torneos, equipos y partidos. Consulta la tabla antes de la corrección, corrige A–B a 1 a 1 mediante el endpoint de `match`, vuelve a consultar y verifica las filas completas y el orden A, B y C. No requiere cambios de producción en `standings` ni cambios en `clean.sql`.

## Alternativas

- **Decisión:** Qué recurso y método HTTP usar para corregir el resultado.
  - **Opción elegida:** `PATCH /api/v1/tournaments/{tournamentId}/matches/{matchId}`, con un body que contiene solo los goles.
  - **Opciones descartadas:** `PUT` o `PATCH` sobre una subruta `/result`, o un `PUT` sobre el partido completo con equipos y fecha repetidos.
  - **Motivo:** la operación modifica una parte acotada del recurso partido y devuelve el recurso completo. El request específico impide editar los demás datos sin exigir al cliente que vuelva a enviarlos ni crear una subruta innecesaria.

- **Decisión:** Cómo encontrar el partido y tratar un partido de otro torneo.
  - **Opción elegida:** Una única consulta `findByIdAndTournamentId(...)` después de validar el torneo, y un `Optional` vacío que deriva en `MatchNotFoundException`.
  - **Opciones descartadas:** buscar solo por id y comparar el torneo en el service, o lanzar una excepción distinta cuando el partido existe en otro torneo.
  - **Motivo:** el filtro compuesto hace que ambos casos tengan exactamente el mismo 404 y mensaje, mantiene la regla en el acceso a datos y evita revelar que el partido pertenece a otro torneo.

- **Decisión:** Cómo persistir la corrección.
  - **Opción elegida:** Modificar la entidad administrada y delegar la escritura al dirty checking de JPA dentro de la transacción del service.
  - **Opciones descartadas:** una consulta `@Modifying` seguida de una nueva lectura, borrar y recrear el partido, o guardar una fila de historial.
  - **Motivo:** la entidad ya se obtiene para construir la respuesta; actualizar sus dos campos evita consultas adicionales, conserva el id y los datos no editables, y cumple que solo se conserva el último resultado.

- **Decisión:** Cómo devolver errores para ambos campos cuando sus valores JSON no son enteros.
  - **Opción elegida:** Recibir los goles como `JsonNode` en un record específico y validarlos independientemente con `@NonNegativeInteger`, antes de que el mapper los convierta a `Integer`.
  - **Opciones descartadas:** usar directamente `Integer` y personalizar `handleHttpMessageNotReadable`, validar manualmente en el controller, o capturar errores de deserialización con mensajes específicos de `match` en el handler global.
  - **Motivo:** la deserialización a `Integer` se interrumpe en el primer valor incompatible y no puede reunir los dos errores de E14. La constraint conserva ambos valores crudos hasta Bean Validation, mantiene el formato en el DTO y reutiliza el 400 y la propiedad `errors` del handler global sin acoplarlo a una feature.

- **Decisión:** Cómo actualizar la tabla de posiciones después de una corrección.
  - **Opción elegida:** No cambiar `standings`: sus consultas existentes recalculan desde los partidos actuales en cada pedido.
  - **Opciones descartadas:** actualizar filas persistidas de posiciones desde `MatchService`, publicar un evento para recalcularlas o guardar el resultado anterior para revertir estadísticas.
  - **Motivo:** el cálculo bajo demanda ya lee `MatchApi`, por lo que refleja la última corrección sin dependencias nuevas, duplicación de datos ni riesgo de estadísticas desactualizadas.
