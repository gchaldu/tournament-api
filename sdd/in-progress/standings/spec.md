---
id: standings
status: draft
related:
---

# Tabla de posiciones del torneo

Necesitamos consultar la tabla de posiciones de un torneo a partir de los partidos jugados que ya están registrados. La tabla ordena a los equipos por puntos, diferencia de gol y goles a favor, y distingue un torneo inexistente de uno sin posiciones para mostrar.

## Requisitos

- R1: Consultar la tabla de posiciones de un torneo usando únicamente los equipos y partidos registrados en ese torneo.
- R2: Calcular los puntos de cada equipo: 3 por cada partido ganado, 1 por cada empate y 0 por cada derrota.
- R3: Ordenar la tabla por puntos de mayor a menor; ante igualdad de puntos, por diferencia de gol de mayor a menor; si persiste la igualdad, por goles a favor de mayor a menor.
- R4: Responder 404 cuando se consulta la tabla de un torneo inexistente.

## Escenarios

### E1 (R1, R2, R3): Calcular los puntos por victorias, empates y derrotas

- **Dado:** Existe un torneo con los equipos A, B, C y D; A le ganó a B por 2 a 0, y C y D empataron 1 a 1.
- **Cuando:** Se solicita la tabla de posiciones de ese torneo.
- **Entonces:** Responde 200 con una fila para cada uno de los cuatro equipos. A tiene 3 puntos, C y D tienen 1 punto cada uno y B tiene 0 puntos. A aparece antes que C y D, y tanto C como D aparecen antes que B.

### E2 (R3): Desempatar por diferencia de gol

- **Dado:** Existe un torneo con los equipos A, B, C y D; A le ganó a C por 2 a 1 y B le ganó a D por 2 a 0.
- **Cuando:** Se solicita la tabla de posiciones de ese torneo.
- **Entonces:** Responde 200 con A y B empatados en 3 puntos y con 2 goles a favor cada uno. B aparece antes que A porque su diferencia de gol es +2, mientras que la de A es +1.

### E3 (R3): Desempatar por goles a favor

- **Dado:** Existe un torneo con los equipos A, B, C y D; A le ganó a C por 3 a 2 y B le ganó a D por 2 a 1.
- **Cuando:** Se solicita la tabla de posiciones de ese torneo.
- **Entonces:** Responde 200 con A y B empatados en 3 puntos y con diferencia de gol +1. A aparece antes que B porque hizo 3 goles a favor, mientras que B hizo 2.

### E4 (R1): Calcular la tabla solo con los partidos del torneo consultado

- **Dado:** Existen dos torneos. En el primero, A le ganó a B por 1 a 0; en el segundo, C perdió con D por 0 a 4.
- **Cuando:** Se solicita la tabla de posiciones del primer torneo.
- **Entonces:** Responde 200 con las posiciones de A y B, sin incluir a C ni a D. A tiene 3 puntos y B tiene 0, sin incorporar el resultado del segundo torneo.

### E5 (R4): Consultar la tabla de un torneo inexistente

- **Dado:** No existe un torneo con id 99.
- **Cuando:** Se solicita su tabla de posiciones.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el torneo con id 99`.

## Fuera de alcance

- Gestión de torneos, equipos y partidos.
- Carga o corrección de resultados posterior al alta de un partido.
- Tabla de goleadores y sanciones.

## Preguntas abiertas

- ¿Cuál debe ser la forma de la respuesta y qué datos debe incluir cada fila de la tabla, además de los valores usados para ordenar?
  Respuesta: <pendiente>
- ¿La tabla debe incluir a todos los equipos registrados aunque todavía no hayan jugado, y qué debe devolver para un torneo existente sin equipos?
  Respuesta: <pendiente>
- ¿Qué orden deben tener dos equipos que siguen empatados después de comparar puntos, diferencia de gol y goles a favor?
  Respuesta: <pendiente>
