---
id: match-deletion
status: approved
related: team-matches
---

# Eliminación de un partido cargado por error

Necesitamos eliminar un partido que se cargó por error. La eliminación es definitiva, sin historial: el partido deja de aparecer en el listado de partidos del torneo, deja de contar en la tabla de posiciones y libera la combinación de equipos y fecha para volver a registrarlo.

## Requisitos

- R13: Eliminar un partido ya registrado del torneo indicado y responder 204 sin contenido.
- R14: Borrar el partido definitivamente, sin guardar historial, de modo que deje de aparecer en el listado de partidos del torneo y se pueda volver a registrar otro partido con los mismos equipos y la misma fecha.
- R15: Dejar de contar el partido eliminado en la tabla de posiciones del torneo.
- R16: Rechazar la eliminación cuando el torneo indicado no existe e informar que el torneo no existe.
- R17: Rechazar con un mismo mensaje la eliminación de un partido inexistente o de un partido perteneciente a otro torneo, informando que el partido no existe en el torneo indicado.

## Escenarios

### E26 (R13): Eliminar un partido registrado

- **Dado:** Existe el torneo con id 1 y tiene registrado el partido con id 1, entre los equipos 1 y 2, con fecha 2026-07-10 y resultado 2 a 1.
- **Cuando:** Se solicita eliminar el partido con id 1 en el torneo con id 1.
- **Entonces:** Responde 204 sin contenido.

### E27 (R14): El partido eliminado deja de aparecer en el listado del torneo

- **Dado:** Existe el torneo con id 1, con los equipos 1, 2 y 3, y tiene dos partidos registrados: el partido con id 1, entre los equipos 1 y 2, con fecha 2026-07-10 y resultado 2 a 1; y el partido con id 2, entre los equipos 1 y 3, con fecha 2026-07-11 y resultado 1 a 0.
- **Cuando:** Se elimina el partido con id 1 y después se solicita el listado de partidos del torneo 1.
- **Entonces:** La eliminación responde 204 sin contenido y el listado responde 200 con un único partido: `id` 2, `tournamentId` 1, `homeTeamId` 1, `awayTeamId` 3, `homeGoals` 1, `awayGoals` 0 y `date` `2026-07-11`. El partido con id 1 no aparece.

### E28 (R14): Volver a registrar un partido con los mismos equipos y la misma fecha después de eliminarlo

- **Dado:** Existe el torneo con id 1, con los equipos 1 y 2, y tiene registrado el partido con id 1, entre los equipos 1 y 2, con fecha 2026-07-10 y resultado 2 a 1.
- **Cuando:** Se elimina el partido con id 1 y luego se solicita registrar en el torneo 1 un partido con los mismos equipos y la misma fecha, con resultado 1 a 1.
- **Entonces:** La eliminación responde 204 sin contenido y el alta responde 201 con el nuevo partido: `id` 2, `tournamentId` 1, `homeTeamId` 1, `awayTeamId` 2, `homeGoals` 1, `awayGoals` 1 y `date` `2026-07-10`. El listado del torneo 1 responde 200 con un único partido con id 2 y resultado 1 a 1.

### E29 (R15): La tabla de posiciones deja de contar el partido eliminado

- **Dado:** Existe el torneo con id 1 con los equipos A (id 1), B (id 2) y C (id 3). A le ganó 1 a 0 a B y 2 a 1 a C; al consultar la tabla antes de la eliminación, A figura con 2 partidos jugados, 2 ganados y 6 puntos.
- **Cuando:** Se elimina el partido con id 1, entre A y B, y se vuelve a consultar la tabla del torneo 1.
- **Entonces:** La eliminación responde 204 sin contenido y la tabla responde 200 con estas filas, en este orden:
  - A: 1 partido jugado, 1 ganado, 0 empatados, 0 perdidos, 2 goles a favor, 1 en contra, diferencia de gol +1 y 3 puntos.
  - B: 0 partidos jugados, 0 ganados, 0 empatados, 0 perdidos, 0 goles a favor, 0 en contra, diferencia de gol 0 y 0 puntos.
  - C: 1 partido jugado, 0 ganados, 0 empatados, 1 perdido, 1 gol a favor, 2 en contra, diferencia de gol -1 y 0 puntos.

### E30 (R16): Rechazar la eliminación en un torneo inexistente

- **Dado:** No existe un torneo con id 99.
- **Cuando:** Se solicita eliminar el partido con id 1 en el torneo con id 99.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el torneo con id 99`.

### E31 (R17): Rechazar la eliminación de un partido inexistente

- **Dado:** Existe el torneo con id 1, pero no tiene ningún partido con id 99.
- **Cuando:** Se solicita eliminar el partido con id 99 en el torneo con id 1.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el partido con id 99 en el torneo con id 1`.

### E32 (R17): Rechazar la eliminación de un partido de otro torneo

- **Dado:** Existen los torneos con ids 1 y 2; el partido con id 1 pertenece al torneo 2 y está registrado entre equipos de ese torneo con fecha 2026-07-10 y resultado 2 a 1.
- **Cuando:** Se solicita eliminar el partido con id 1 usando la ruta del torneo 1.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el partido con id 1 en el torneo con id 1`. El partido del torneo 2 sigue existiendo: el listado de partidos del torneo 2 responde 200 con ese partido.

## Fuera de alcance

- Restauración de partidos eliminados e historial de eliminaciones.
- Eliminación o modificación de torneos y equipos.
- Cambios en el alta y en la corrección de resultados de partidos.
- Tabla de goleadores y sanciones.

## Preguntas abiertas

- Sin elementos.
