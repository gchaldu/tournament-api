---
id: team-matches
status: approved
related: match-result-correction
---

# Consulta de los partidos de un equipo

Necesitamos consultar dentro de un torneo todos los partidos que jugó un equipo, ya sea como local o como visitante. La respuesta reutiliza los datos y el orden del listado de partidos del torneo, y distingue un equipo sin partidos de un torneo o equipo inválido para esa ruta.

## Requisitos

- R9: Listar los partidos de un equipo dentro del torneo indicado, incluyendo aquellos en los que fue local y aquellos en los que fue visitante, sin incluir partidos de otros equipos ni de otros torneos. Cada partido lleva `id`, `tournamentId`, `homeTeamId`, `awayTeamId`, `homeGoals`, `awayGoals` y `date`, igual que en el listado de partidos del torneo.
- R10: Ordenar los partidos del equipo por fecha ascendente, del más antiguo al más nuevo, y desempatar los de la misma fecha por id ascendente.
- R11: Responder 200 con una lista vacía cuando el torneo y el equipo son válidos para la ruta, pero el equipo todavía no jugó ningún partido.
- R12: Responder 404 cuando el torneo no exista, cuando el equipo no exista o cuando el equipo pertenezca a otro torneo, conservando los mensajes ya usados por el alta de partidos.

## Escenarios

### E20 (R9): Listar los partidos de un equipo como local y visitante

- **Dado:** Existe el torneo con id 1, con los equipos A (id 1), B (id 2), C (id 3) y D (id 4). Están registrados el partido con id 1, A–B, resultado 2 a 1 y fecha 2026-07-10; el partido con id 2, C–A, resultado 0 a 3 y fecha 2026-07-11; y el partido con id 3, B–C, resultado 1 a 1 y fecha 2026-07-12. En el torneo con id 2 existe además el partido con id 4 entre los equipos E (id 5) y F (id 6).
- **Cuando:** Se solicita el listado de partidos del equipo A en el torneo 1.
- **Entonces:** Responde 200 con una lista de dos partidos, en este orden: primero `id` 1, `tournamentId` 1, `homeTeamId` 1, `awayTeamId` 2, `homeGoals` 2, `awayGoals` 1 y `date` `2026-07-10`; después `id` 2, `tournamentId` 1, `homeTeamId` 3, `awayTeamId` 1, `homeGoals` 0, `awayGoals` 3 y `date` `2026-07-11`. No incluye los partidos 3 y 4 porque A no participó en ellos.

### E21 (R10): Ordenar los partidos del equipo por fecha e id

- **Dado:** Existe el torneo con id 1, con los equipos A (id 1), B (id 2) y C (id 3). Se registraron en este orden: el partido con id 1, C–A, con fecha 2026-07-12; el partido con id 2, B–A, con fecha 2026-07-10; y el partido con id 3, A–C, con fecha 2026-07-10.
- **Cuando:** Se solicita el listado de partidos del equipo A en el torneo 1.
- **Entonces:** Responde 200 con los ids 2, 3 y 1, en ese orden: los partidos 2 y 3 van primero por tener la fecha más antigua y, como comparten fecha, se ordenan por id; el partido 1 va último por ser el más reciente.

### E22 (R11): Listar los partidos de un equipo que todavía no jugó

- **Dado:** Existe el torneo con id 1, con los equipos A (id 1), B (id 2) y C (id 3). Solo está registrado el partido con id 1 entre B y C; A no participó en ningún partido.
- **Cuando:** Se solicita el listado de partidos del equipo A en el torneo 1.
- **Entonces:** Responde 200 con una lista vacía.

### E23 (R12): Rechazar la consulta en un torneo inexistente

- **Dado:** No existe un torneo con id 99.
- **Cuando:** Se solicita el listado de partidos del equipo con id 1 en el torneo 99.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el torneo con id 99`.

### E24 (R12): Rechazar la consulta de un equipo inexistente

- **Dado:** Existe el torneo con id 1, pero no existe un equipo con id 99.
- **Cuando:** Se solicita el listado de partidos del equipo 99 en el torneo 1.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el equipo con id 99 en el torneo con id 1`.

### E25 (R12): Rechazar la consulta de un equipo de otro torneo

- **Dado:** Existen los torneos con ids 1 y 2, y el equipo A con id 1 pertenece al torneo 2.
- **Cuando:** Se solicita el listado de partidos del equipo A usando la ruta del torneo 1.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el equipo con id 1 en el torneo con id 1`.

## Fuera de alcance

- Alta, corrección, eliminación y consulta individual de partidos.
- Filtros adicionales por fecha, resultado o condición de local o visitante, y paginación.
- Gestión de torneos y equipos.
- Tabla de posiciones, goleadores y sanciones.

## Preguntas abiertas

- Sin elementos.
