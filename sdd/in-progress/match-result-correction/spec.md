---
id: match-result-correction
status: approved
related: match
---

# Corrección del resultado de un partido

Necesitamos corregir los goles del local y del visitante de un partido ya registrado. La corrección puede repetirse, no conserva resultados anteriores y la tabla de posiciones se calcula con el último resultado registrado.

## Requisitos

- R3: Corregir únicamente los goles del local y del visitante de un partido ya registrado, conservando sin cambios su torneo, sus equipos y su fecha, y responder con el partido completo, con los mismos datos que devuelve el alta.
- R4: Exigir los goles del local y del visitante como valores enteros obligatorios y mayores o iguales que cero; rechazar la corrección con un error por cada campo inválido y sin cambiar el partido cuando no se cumpla.
- R5: Rechazar la corrección cuando el torneo indicado no exista e informar que el torneo no existe.
- R6: Rechazar con un mismo mensaje la corrección de un partido inexistente o de un partido perteneciente a otro torneo, informando que el partido no existe en el torneo indicado.
- R7: Permitir corregir un resultado todas las veces que sea necesario, conservando únicamente la última corrección y sin guardar el resultado anterior.
- R8: Calcular la tabla de posiciones con el resultado corregido, de modo que reemplace al resultado anterior en las estadísticas y los puntos.

## Escenarios

### E11 (R3): Corregir el resultado de un partido registrado

- **Dado:** Existe el torneo con id 1 y tiene registrado el partido con id 1, entre los equipos 1 y 2, con fecha 2026-07-10 y resultado 2 a 0.
- **Cuando:** Se solicita corregir ese partido en ese torneo con 0 goles del local y 0 goles del visitante.
- **Entonces:** Responde 200 con el partido completo, con los mismos campos que devuelve el alta: `id` vale 1, `tournamentId` vale 1, `homeTeamId` vale 1, `awayTeamId` vale 2, `homeGoals` vale 0, `awayGoals` vale 0 y `date` es `2026-07-10`. El torneo, los equipos y la fecha conservan sus valores originales; solo cambian los goles.

### E12 (R4): Rechazar una corrección sin los dos valores de goles

- **Dado:** Existe el torneo con id 1 y tiene registrado el partido con id 1 con resultado 2 a 0.
- **Cuando:** Se solicita corregir ese partido sin informar `homeGoals` ni `awayGoals`.
- **Entonces:** Responde 400 con un `ProblemDetail` cuya propiedad `errors` contiene una entrada para `homeGoals` que informa que los goles del equipo local son obligatorios y otra para `awayGoals` que informa que los goles del equipo visitante son obligatorios. El partido conserva el resultado 2 a 0.

### E13 (R4): Rechazar una corrección con goles negativos

- **Dado:** Existe el torneo con id 1 y tiene registrado el partido con id 1 con resultado 2 a 0.
- **Cuando:** Se solicita corregir ese partido con `homeGoals` en -1 y `awayGoals` en -2.
- **Entonces:** Responde 400 con un `ProblemDetail` cuya propiedad `errors` contiene una entrada para `homeGoals` que informa que los goles del equipo local no pueden ser negativos y otra para `awayGoals` que informa que los goles del equipo visitante no pueden ser negativos. El partido conserva el resultado 2 a 0.

### E14 (R4): Rechazar una corrección con goles que no son enteros

- **Dado:** Existe el torneo con id 1 y tiene registrado el partido con id 1 con resultado 2 a 0.
- **Cuando:** Se solicita corregir ese partido con `homeGoals` en 1.5 y `awayGoals` en el texto `dos`.
- **Entonces:** Responde 400 con un `ProblemDetail` cuya propiedad `errors` contiene una entrada para `homeGoals` y otra para `awayGoals`, cada una con el mensaje de que el valor debe ser un número entero. El partido conserva el resultado 2 a 0.

### E15 (R5): Rechazar una corrección en un torneo inexistente

- **Dado:** No existe un torneo con id 99.
- **Cuando:** Se solicita corregir el partido con id 1 en el torneo con id 99, con 1 gol del local y 1 del visitante.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el torneo con id 99`.

### E16 (R6): Rechazar una corrección de un partido inexistente

- **Dado:** Existe el torneo con id 1, pero no tiene ningún partido con id 99.
- **Cuando:** Se solicita corregir el partido con id 99 en el torneo con id 1, con 1 gol del local y 1 del visitante.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el partido con id 99 en el torneo con id 1`.

### E17 (R6): Rechazar una corrección de un partido de otro torneo

- **Dado:** Existen los torneos con ids 1 y 2; el partido con id 1 pertenece al torneo 2 y tiene resultado 2 a 0.
- **Cuando:** Se solicita corregir el partido con id 1 usando la ruta del torneo 1, con 1 gol del local y 1 del visitante.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el partido con id 1 en el torneo con id 1`. El partido del torneo 2 conserva el resultado 2 a 0.

### E18 (R7): Corregir varias veces el resultado de un mismo partido

- **Dado:** Existe el torneo con id 1 y tiene registrado un único partido, con id 1 y resultado 2 a 0; ya se corrigió una vez a 1 a 1.
- **Cuando:** Se solicita corregir nuevamente ese partido a 3 goles del local y 2 del visitante, y después se listan los partidos del torneo.
- **Entonces:** La segunda corrección responde 200 con `homeGoals` en 3 y `awayGoals` en 2. El listado responde 200 con un único partido con id 1 y resultado 3 a 2, sin conservar ni exponer los resultados anteriores 2 a 0 y 1 a 1.

### E19 (R8): Recalcular los puntos con el resultado corregido

- **Dado:** En el torneo con id 1, el equipo A le ganó 1 a 0 al equipo B y 2 a 1 al equipo C, por lo que A tiene 6 puntos; al consultar la tabla antes de la corrección, A figura con 2 partidos jugados, 2 ganados y 6 puntos.
- **Cuando:** Se corrige el partido entre A y B a 1 a 1 y se vuelve a consultar la tabla del torneo 1.
- **Entonces:** La corrección responde 200 y la tabla responde 200 calculada con el nuevo resultado: A tiene 2 partidos jugados, 1 ganado, 1 empatado, 3 goles a favor, 2 en contra, diferencia de gol +1 y 4 puntos; B tiene 1 empate y 1 punto; C tiene 1 derrota y 0 puntos. El orden es A, B y C.

## Fuera de alcance

- Eliminación y consulta individual de partidos.
- Gestión de torneos y equipos.
- Tabla de goleadores y sanciones.

## Preguntas abiertas

- ¿La corrección cambia únicamente `homeGoals` y `awayGoals`, y conserva sin cambios el torneo, los equipos y la fecha?
  Respuesta: Sí. El issue es correcto: los equipos, la fecha y el torneo no se modifican. Se corrigen solo los goles del local y los del visitante.
