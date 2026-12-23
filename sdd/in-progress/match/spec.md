---
id: match
status: approved
related:
---

# Registro y consulta de partidos jugados de un torneo

Necesitamos registrar los partidos jugados de un torneo y consultarlos. Un partido tiene equipo local, equipo visitante, goles de cada uno y fecha. El resultado se carga junto con el partido. Incluye el alta de un partido en un torneo y el listado de los partidos de un torneo.

## Requisitos

- R1: Registrar un partido jugado en un torneo con su equipo local, equipo visitante, goles de cada equipo y fecha, cargando el resultado junto con el partido, y devolver el partido creado con su id.
- R2: Listar los partidos de un torneo, con el id, el equipo local, el equipo visitante, los goles de cada equipo y la fecha de cada partido.

## Escenarios

### E1 (R1): Registrar un partido válido en un torneo

- **Dado:** Existen un torneo y dos equipos de ese torneo, y se dispone de los goles de cada equipo y de la fecha del partido.
- **Cuando:** Se solicita el alta del partido en ese torneo, con un equipo como local, el otro como visitante y su resultado.
- **Entonces:** Responde 201 con el partido creado, incluyendo su id, el torneo, el equipo local, el equipo visitante, los goles de cada equipo y la fecha.

### E2 (R2): Listar los partidos registrados en un torneo

- **Dado:** Existe un torneo con partidos registrados y existen partidos en otros torneos.
- **Cuando:** Se solicita el listado de partidos de ese torneo.
- **Entonces:** Responde 200 con todos los partidos de ese torneo, incluyendo el id, el equipo local, el equipo visitante, los goles de cada equipo y la fecha de cada uno, sin incluir partidos de otros torneos. Los partidos van ordenados por fecha, del más antiguo al más nuevo, y los de la misma fecha, por id de menor a mayor.

### E3 (R2): Listar los partidos de un torneo sin registros

- **Dado:** Existe un torneo sin partidos registrados.
- **Cuando:** Se solicita el listado de partidos de ese torneo.
- **Entonces:** Responde 200 con una lista vacía.

### E4 (R1): Rechazar un alta en un torneo inexistente

- **Dado:** No existe un torneo con el id indicado.
- **Cuando:** Se solicita el alta de un partido en ese torneo.
- **Entonces:** No se registra el partido y se responde 404 con un `ProblemDetail` que informa que el torneo no existe.

### E5 (R1): Rechazar un equipo de otro torneo

- **Dado:** Existen dos torneos, cada uno con equipos registrados.
- **Cuando:** Se solicita el alta de un partido en el primer torneo con un equipo del segundo.
- **Entonces:** No se registra el partido y se responde 404 con un `ProblemDetail` que informa que el equipo no existe en ese torneo.

### E6 (R1): Rechazar un partido de un equipo contra sí mismo

- **Dado:** Existe un torneo con un equipo registrado.
- **Cuando:** Se solicita el alta de un partido con ese equipo como local y como visitante.
- **Entonces:** No se registra el partido y se responde 400 con un `ProblemDetail` que informa que los equipos deben ser distintos.

### E7 (R1): Rechazar goles negativos

- **Dado:** Existe un torneo con dos equipos registrados.
- **Cuando:** Se solicita el alta de un partido con los goles del equipo local en -1.
- **Entonces:** No se registra el partido y se responde 400 con un `ProblemDetail` que tiene un error para los goles del equipo local.

### E8 (R1): Rechazar una fecha futura

- **Dado:** Existe un torneo con dos equipos registrados.
- **Cuando:** Se solicita el alta de un partido con la fecha de mañana.
- **Entonces:** No se registra el partido y se responde 400 con un `ProblemDetail` que tiene un error para la fecha.

### E9 (R1): Rechazar un partido repetido

- **Dado:** Existe un torneo con un partido registrado.
- **Cuando:** Se solicita el alta de otro partido en ese torneo con el mismo local, el mismo visitante y la misma fecha.
- **Entonces:** No se registra el nuevo partido y se responde 409 con un `ProblemDetail` que informa que el partido ya está registrado.

### E10 (R2): Listar los partidos de un torneo inexistente

- **Dado:** No existe un torneo con el id indicado.
- **Cuando:** Se solicita el listado de partidos de ese torneo.
- **Entonces:** Responde 404 con un `ProblemDetail` que informa que el torneo no existe.

## Fuera de alcance

- Actualización, eliminación y consulta individual de partidos.
- Carga o corrección de resultados posterior al alta del partido.
- Gestión de torneos y equipos.
- Tabla de posiciones, goleadores y sanciones.

## Preguntas abiertas

- ¿Cómo se identifican el torneo, el equipo local y el equipo visitante en el alta, y cómo se representan el torneo y los equipos en las respuestas?
  Respuesta: Por su id, en el alta y en las respuestas. El torneo llega por la ruta, como en equipos.
- ¿Qué respuesta debe devolverse al registrar un partido o solicitar el listado de un torneo inexistente?
  Respuesta: 404, con un mensaje que informa que el torneo no existe.
- ¿Los equipos local y visitante deben existir y pertenecer al torneo indicado, y qué respuesta debe devolverse si no se cumple?
  Respuesta: Sí. Si un equipo no existe o es de otro torneo, se responde 404 con el mismo mensaje: el equipo no existe en ese torneo.
- ¿El equipo local y el equipo visitante deben ser distintos, y qué respuesta debe devolverse si son el mismo?
  Respuesta: Sí, deben ser distintos. Si son el mismo, se responde 400.
- ¿Qué validaciones deben cumplir los goles: obligatoriedad, tipo y valores permitidos?
  Respuesta: Los goles de los dos equipos son obligatorios, son números enteros y van de 0 en adelante. Si no cumplen, se responde 400.
- ¿Qué validaciones debe cumplir la fecha: obligatoriedad, formato, si incluye hora, si admite fechas futuras y si debe estar dentro de las fechas del torneo?
  Respuesta: La fecha es obligatoria, con el formato AAAA-MM-DD y sin hora. No puede ser futura, porque el partido ya se jugó. Si no cumple, se responde 400. No se controla que esté dentro de las fechas del torneo.
- ¿Se permite registrar más de un partido con el mismo torneo, equipos y fecha?
  Respuesta: No, con el mismo local, el mismo visitante y la misma fecha: se responde 409. En otra fecha, los mismos equipos pueden volver a jugar.
- ¿En qué orden deben devolverse los partidos en el listado de un torneo?
  Respuesta: Por fecha, del más antiguo al más nuevo. Si dos partidos tienen la misma fecha, por id de menor a mayor.
