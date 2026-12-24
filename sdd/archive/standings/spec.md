---
id: standings
status: approved
related:
---

# Tabla de posiciones del torneo

Necesitamos consultar la tabla de posiciones de un torneo a partir de sus equipos y partidos jugados ya registrados. La respuesta incluye todos los equipos del torneo, calcula sus estadísticas y los ordena por puntos, diferencia de gol, goles a favor e id de equipo.

## Requisitos

- R1: Consultar la tabla de posiciones de un torneo como una lista directa, usando únicamente los equipos y partidos registrados en ese torneo e incluyendo todos sus equipos, incluso los que todavía no jugaron. Cada fila contiene id y nombre del equipo, partidos jugados, ganados, empatados y perdidos, goles a favor y en contra, diferencia de gol y puntos; la posición se deduce del orden de la lista.
- R2: Calcular las estadísticas de cada equipo a partir de sus partidos: una victoria suma 3 puntos, un empate 1 y una derrota 0. Un equipo que todavía no jugó tiene todas sus estadísticas en cero.
- R3: Ordenar la tabla por puntos de mayor a menor; ante igualdad de puntos, por diferencia de gol de mayor a menor; si persiste la igualdad, por goles a favor de mayor a menor; y, si los equipos siguen empatados, por id de equipo ascendente.
- R4: Responder 404 cuando se consulta la tabla de un torneo inexistente. Un torneo existente sin equipos responde 200 con una lista vacía.

## Escenarios

### E1 (R1, R2, R3): Calcular estadísticas y puntos por victorias, empates y derrotas

- **Dado:** Existe un torneo con los equipos A (id 1), B (id 2), C (id 3) y D (id 4); A le ganó a B por 2 a 0, y C y D empataron 1 a 1.
- **Cuando:** Se solicita la tabla de posiciones de ese torneo.
- **Entonces:** Responde 200 con una lista directa de cuatro filas, sin un campo de posición, ordenada como A, C, D y B. C aparece antes que D porque ambos empatan en puntos, diferencia de gol y goles a favor, y el id 3 es menor que el 4. Las filas contienen exactamente estos valores:

  | Equipo | PJ | G | E | P | GF | GC | DG | Puntos |
  |--------|----|---|---|---|----|----|----|--------|
  | A (id 1) | 1 | 1 | 0 | 0 | 2 | 0 | +2 | 3 |
  | C (id 3) | 1 | 0 | 1 | 0 | 1 | 1 | 0 | 1 |
  | D (id 4) | 1 | 0 | 1 | 0 | 1 | 1 | 0 | 1 |
  | B (id 2) | 1 | 0 | 0 | 1 | 0 | 2 | -2 | 0 |

### E2 (R3): Desempatar por diferencia de gol

- **Dado:** Existe un torneo con los equipos A, B, C y D; A le ganó a C por 2 a 1 y B le ganó a D por 2 a 0.
- **Cuando:** Se solicita la tabla de posiciones de ese torneo.
- **Entonces:** Responde 200 con A y B empatados en 3 puntos y con 2 goles a favor cada uno. B aparece antes que A porque su diferencia de gol es +2, mientras que la de A es +1.

### E3 (R3): Desempatar por goles a favor

- **Dado:** Existe un torneo con los equipos A, B, C y D; A le ganó a C por 3 a 2 y B le ganó a D por 2 a 1.
- **Cuando:** Se solicita la tabla de posiciones de ese torneo.
- **Entonces:** Responde 200 con A y B empatados en 3 puntos y con diferencia de gol +1. A aparece antes que B porque hizo 3 goles a favor, mientras que B hizo 2.

### E4 (R1, R2): Calcular la tabla solo con los equipos y partidos del torneo consultado

- **Dado:** Existen dos torneos. En el primero, A le ganó a B por 1 a 0; en el segundo, C perdió con D por 0 a 4.
- **Cuando:** Se solicita la tabla de posiciones del primer torneo.
- **Entonces:** Responde 200 con una lista de dos filas, A y B, sin incluir a C ni a D. A aparece primero con 3 puntos, un partido ganado, un gol a favor y diferencia de gol +1; B aparece después con 0 puntos, un partido perdido, un gol en contra y diferencia de gol -1, sin incorporar el resultado del segundo torneo.

### E5 (R4): Consultar la tabla de un torneo inexistente

- **Dado:** No existe un torneo con id 99.
- **Cuando:** Se solicita su tabla de posiciones.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el torneo con id 99`.

### E6 (R1, R2, R3): Incluir equipos que todavía no jugaron

- **Dado:** Existe un torneo con los equipos A (id 1), B (id 2) y C (id 3), sin partidos registrados.
- **Cuando:** Se solicita la tabla de posiciones de ese torneo.
- **Entonces:** Responde 200 con las filas de A, B y C en ese orden, por id ascendente. En las tres filas, partidos jugados, ganados, empatados, perdidos, goles a favor, goles en contra, diferencia de gol y puntos valen 0.

### E7 (R4): Consultar la tabla de un torneo sin equipos

- **Dado:** Existe un torneo sin equipos registrados.
- **Cuando:** Se solicita su tabla de posiciones.
- **Entonces:** Responde 200 con una lista vacía.

## Fuera de alcance

- Gestión de torneos, equipos y partidos.
- Carga o corrección de resultados posterior al alta de un partido.
- Tabla de goleadores y sanciones.

## Preguntas abiertas

- ¿Cuál debe ser la forma de la respuesta y qué datos debe incluir cada fila?
  Respuesta: Una lista directa con id y nombre del equipo, partidos jugados, ganados, empatados y perdidos, goles a favor y en contra, diferencia de gol y puntos. La posición se deduce del orden.
- ¿Deben aparecer los equipos que todavía no jugaron y qué se devuelve si el torneo no tiene equipos?
  Respuesta: Incluir todos los equipos registrados, con estadísticas en cero si no jugaron. Un torneo existente sin equipos responde 200 con una lista vacía.
- ¿Cómo se ordenan los equipos que permanecen empatados en puntos, diferencia de gol y goles a favor?
  Respuesta: Por id de equipo ascendente, para garantizar un orden determinista.
