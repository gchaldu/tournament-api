---
id: team
status: approved
related:
---

# Registro y consulta de equipos de un torneo

Necesitamos registrar los equipos de un torneo y consultarlos. Un equipo tiene nombre y pertenece a un solo torneo. Incluye el alta de un equipo en un torneo y el listado de los equipos de un torneo.

## Requisitos

- R1: Registrar un equipo con nombre en un torneo y devolver el equipo creado con su id y el id del torneo al que pertenece.
- R2: Listar los equipos de un torneo, con el id, el nombre y el id del torneo de cada equipo.

## Escenarios

### E1 (R1): Registrar un equipo válido en un torneo

- **Dado:** Existe un torneo y se dispone del nombre de un equipo con un valor válido.
- **Cuando:** Se solicita el alta del equipo en ese torneo.
- **Entonces:** Responde 201 con el equipo creado, incluyendo su id, nombre y el id del torneo al que pertenece.

### E2 (R2): Listar los equipos registrados en un torneo

- **Dado:** Existe un torneo con equipos registrados y existen equipos en otros torneos.
- **Cuando:** Se solicita el listado de equipos de ese torneo.
- **Entonces:** Responde 200 con todos los equipos de ese torneo, incluyendo el id, nombre y id del torneo de cada uno, sin incluir equipos de otros torneos. Los equipos van ordenados por id, de menor a mayor.

### E3 (R2): Listar los equipos de un torneo sin registros

- **Dado:** Existe un torneo sin equipos registrados.
- **Cuando:** Se solicita el listado de equipos de ese torneo.
- **Entonces:** Responde 200 con una lista vacía.

### E4 (R1): Rechazar un alta sin nombre

- **Dado:** Existe un torneo sin equipos registrados.
- **Cuando:** Se solicita el alta de un equipo con el nombre vacío en ese torneo.
- **Entonces:** No se registra el equipo y se responde 400 con un `ProblemDetail` que tiene un error para el nombre.

### E5 (R1): Rechazar un nombre repetido en el mismo torneo

- **Dado:** Existe un torneo con un equipo registrado.
- **Cuando:** Se solicita el alta de otro equipo con el mismo nombre en ese torneo.
- **Entonces:** No se registra el nuevo equipo y se responde 409 con un `ProblemDetail` que informa que el torneo ya tiene un equipo con ese nombre.

### E6 (R1): Rechazar un alta en un torneo inexistente

- **Dado:** No existe un torneo con el id indicado.
- **Cuando:** Se solicita el alta de un equipo en ese torneo.
- **Entonces:** No se registra el equipo y se responde 404 con un `ProblemDetail` que informa que el torneo no existe.

### E7 (R2): Listar los equipos de un torneo inexistente

- **Dado:** No existe un torneo con el id indicado.
- **Cuando:** Se solicita el listado de equipos de ese torneo.
- **Entonces:** Responde 404 con un `ProblemDetail` que informa que el torneo no existe.

### E8 (R1): Registrar el mismo nombre en otro torneo

- **Dado:** Existen dos torneos y el primero tiene un equipo registrado.
- **Cuando:** Se solicita el alta de un equipo con el mismo nombre en el segundo torneo.
- **Entonces:** Responde 201 con el equipo creado en el segundo torneo.

## Fuera de alcance

- Actualización, eliminación y consulta individual de equipos.
- Cambio de un equipo de torneo.
- Gestión de torneos y partidos.
- Tabla de posiciones, goleadores y sanciones.

## Preguntas abiertas

- ¿Qué restricciones debe cumplir el nombre: obligatoriedad, longitud y unicidad dentro del torneo y entre torneos?
  Respuesta: El nombre es obligatorio. Un valor vacío o con solo espacios no vale. Tiene hasta 100 caracteres. No se puede repetir dentro del mismo torneo, y distingue mayúsculas de minúsculas. En torneos distintos se puede repetir.
- ¿Qué respuesta debe devolverse al intentar registrar un equipo en un torneo inexistente?
  Respuesta: 404, con un mensaje que informa que el torneo no existe.
- ¿Qué respuesta debe devolverse al solicitar el listado de equipos de un torneo inexistente?
  Respuesta: 404, con el mismo mensaje. La lista vacía es solo para un torneo que existe y no tiene equipos.
- ¿En qué orden deben devolverse los equipos en el listado de un torneo?
  Respuesta: Por id, de menor a mayor.
