---
id: match-deletion
status: approved
---

# Eliminación de un partido cargado por error

## Resumen

Se extiende `match` con `DELETE /api/v1/tournaments/{tournamentId}/matches/{matchId}` y el flujo `MatchController` → `MatchService` → `MatchRepository`. El service valida primero el torneo, busca el partido dentro de ese torneo con la misma consulta y excepción que la corrección y lo elimina físicamente con `MatchRepository.delete(...)`; el controller responde 204 sin cuerpo. `standings` y los listados se reutilizan sin cambios porque leen los partidos existentes en cada consulta, y la restricción única de la tabla deja de considerar el partido eliminado.

## Endpoints

| Método | Ruta | Recibe | Devuelve |
|--------|------|--------|----------|
| DELETE | `/api/v1/tournaments/{tournamentId}/matches/{matchId}` | `tournamentId: Long` y `matchId: Long` por ruta | Sin cuerpo |

## Modelo de datos

- Sin elementos.

## Clases por capa

### `match.controller`

- `MatchController`: suma `deleteMatch(@PathVariable Long tournamentId, @PathVariable Long matchId)`, anotado con `@DeleteMapping("/{matchId}")`. Delega en `MatchService.deleteMatch(tournamentId, matchId)` y responde con `ResponseEntity.noContent().build()`, es decir 204 sin cuerpo. No atrapa excepciones y no accede al repository.

### `match.service`

- `MatchService`: suma `deleteMatch(Long tournamentId, Long matchId)` anotado con `@Transactional`.
  - Ejecuta primero `TournamentApi.validateTournamentExists(tournamentId)`: un torneo inexistente produce el 404 con `No existe el torneo con id <tournamentId>` de E30 antes de buscar el partido.
  - Busca con `MatchRepository.findByIdAndTournamentId(matchId, tournamentId)`. Si no hay resultado, lanza `MatchNotFoundException`; la misma consulta y la misma excepción cubren el partido inexistente de E31 y el partido de otro torneo de E32 con el mensaje que ya usa la corrección.
  - Elimina la entidad encontrada con `MatchRepository.delete(match)`. JPA ejecuta el `DELETE` al confirmar la transacción: no se marca ni se guarda historial, y el partido deja de existir para todas las consultas, cubriendo E26, E27 y E28.
  - El resto de los métodos queda sin cambios.

### `match.repository`

- `MatchRepository`: se reutiliza sin cambios. `findByIdAndTournamentId(...)` acota la búsqueda al torneo y `delete(...)`, heredado de `JpaRepository`, ejecuta el borrado físico. `existsDuplicate(...)` deja de ver el partido eliminado, por lo que el alta de E28 se permite sin cambiar la restricción única de la base.

### `match.model`

- `Match`: se reutiliza sin cambios. No se agregan columnas ni campos de borrado lógico.

### `match.exception`

- `MatchNotFoundException`: se reutiliza sin cambios. Su mensaje `No existe el partido con id <matchId> en el torneo con id <tournamentId>` es el que exigen E31 y E32.

### `tournament.api`

- `TournamentApi`: se reutiliza sin cambios. `validateTournamentExists(...)` conserva `TournamentNotFoundException`, el mensaje `No existe el torneo con id <id>` y el 404 de E30.

### `shared.error`

- `GlobalExceptionHandler`: se reutiliza sin cambios. Las dos `NotFoundException` existentes siguen respondiendo 404 con `ProblemDetail` y su `detail`.

### `standings.service`

- `StandingsService`: se reutiliza sin cambios. Cada consulta vuelve a obtener los `MatchSummary` y recalcula estadísticas y puntos; al no existir el partido eliminado, la tabla deja de contarlo y se cubre E29 sin eventos ni datos derivados persistidos.

### `match.api`

- `MatchApi` y `MatchSummary`: se reutilizan sin cambios. `listMatchSummaries(...)` lee los partidos que siguen existiendo, por lo que el eliminado no llega a la tabla de posiciones.

### `match` (tests)

- `MatchScenarioTests`: suma E26, E27, E28, E30, E31 y E32 con la aplicación completa, `MockMvc`, Testcontainers y las clases reales. Los torneos, equipos y partidos iniciales se crean con los endpoints existentes; la eliminación se ejecuta con `delete(...)` y se comprueba el 204 sin cuerpo, el listado posterior, el re-alta con los mismos equipos y fecha y los dos 404 con su `detail`.
- E27 incluye un segundo partido para verificar que el listado conserva solo los no eliminados; E28 vuelve a registrar con los mismos equipos y fecha y comprueba el nuevo id y el listado; E32 verifica además que el partido del torneo 2 sigue en su listado. No se agregan mocks, una clase `ScenarioTests` nueva ni cambios en `clean.sql`.

### `standings` (tests)

- `StandingsScenarioTests`: suma E29 reutilizando sus helpers para crear torneos, equipos y partidos. Consulta la tabla antes de eliminar, elimina el partido A–B por el endpoint de `match`, vuelve a consultar y verifica las filas completas y el orden A, B y C. No requiere cambios de producción en `standings` ni cambios en `clean.sql`.

## Alternativas

- **Decisión:** Qué método y ruta usar para eliminar el partido.
  - **Opción elegida:** `DELETE /api/v1/tournaments/{tournamentId}/matches/{matchId}`.
  - **Opciones descartadas:** `POST` a una subruta `/delete`, o `DELETE` con parámetros de consulta.
  - **Motivo:** sigue la ruta del recurso partido ya usada por la corrección y la identificación por torneo y partido en la ruta; es el método esperado para una eliminación sin representación de respuesta.

- **Decisión:** Cómo borrar el partido.
  - **Opción elegida:** Borrado físico con `MatchRepository.delete(match)` sobre la entidad encontrada, sin migración.
  - **Opciones descartadas:** borrado lógico con una columna `deleted` y filtros en todas las consultas, o guardar el partido en una tabla de historial antes de borrarlo.
  - **Motivo:** el issue pide que se borre para siempre sin historial. El borrado físico hace que listados, búsquedas, tabla de posiciones y la restricción única dejen de considerar el partido sin código ni esquema adicional.

- **Decisión:** Cómo localizar el partido y cubrir el partido inexistente y el de otro torneo.
  - **Opción elegida:** La misma consulta `findByIdAndTournamentId(matchId, tournamentId)` y la misma `MatchNotFoundException` de la corrección, después de validar el torneo.
  - **Opciones descartadas:** `existsById` seguido de `deleteById`, buscar solo por id y comparar el torneo en el service, o lanzar una excepción distinta para el partido de otro torneo.
  - **Motivo:** reutiliza el 404 y el mensaje exacto que pide el issue, no revela si el partido existe en otro torneo y borra la entidad que se acaba de encontrar.

- **Decisión:** Cómo hacer que la tabla de posiciones deje de contar el partido eliminado.
  - **Opción elegida:** No cambiar `standings`: sus consultas recalculan desde los partidos existentes en cada pedido.
  - **Opciones descartadas:** persistir estadísticas y actualizarlas al eliminar, o publicar un evento para recalcular la tabla.
  - **Motivo:** `StandingsService` ya deriva las estadísticas de `MatchApi.listMatchSummaries(...)`; al desaparecer la fila del partido, el cálculo deja de contarlo sin nuevas dependencias ni riesgo de datos desactualizados.

- **Decisión:** Qué status y cuerpo devolver al eliminar correctamente.
  - **Opción elegida:** 204 sin contenido con `ResponseEntity.noContent().build()`.
  - **Opciones descartadas:** 200 con el partido eliminado o 200 con un mensaje.
  - **Motivo:** el issue exige 204 sin contenido, y es la respuesta estándar de una eliminación exitosa sin representación.
