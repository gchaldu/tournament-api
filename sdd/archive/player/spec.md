---
id: player
status: approved
related:
---

# Registro y consulta de jugadores de un equipo

Necesitamos cargar los jugadores de cada equipo y poder consultarlos. Un jugador tiene nombre y número de camiseta y pertenece a un solo equipo. Incluye el alta de jugadores en un equipo de un torneo y el listado de los jugadores de ese equipo.

## Requisitos

- R1: Registrar un jugador con nombre y número de camiseta en un equipo de un torneo y devolver el jugador creado con su id, su nombre, su número de camiseta y el id del equipo.
- R2: Validar el nombre y el número de camiseta y rechazar con 400 y un error por cada campo inválido: el nombre es obligatorio, no puede tener solo espacios y admite hasta 100 caracteres; el número de camiseta es obligatorio, es un número entero y va de 1 a 99.
- R3: Permitir repetir el nombre de un jugador y permitir el mismo número de camiseta en equipos distintos, pero rechazar con 409 un número de camiseta ya usado dentro del mismo equipo.
- R4: Listar los jugadores de un equipo con su id, su nombre, su número de camiseta y el id del equipo, ordenados por número de camiseta de menor a mayor, sin incluir jugadores de otros equipos, y responder 200 con una lista vacía cuando el equipo no tiene jugadores.
- R5: Responder 404 en el alta y en el listado cuando el torneo no exista, informando que el torneo no existe.
- R6: Responder 404 en el alta y en el listado cuando el equipo no exista o pertenezca a otro torneo, con el mismo mensaje que ya usa el alta de partidos.

## Escenarios

### E1 (R1): Registrar un jugador válido en un equipo

- **Dado:** Existe el torneo con id 1, con el equipo A (id 1).
- **Cuando:** Se solicita el alta de un jugador con nombre `Juan Pérez` y número de camiseta 10 en el equipo A del torneo 1.
- **Entonces:** Responde 201 con el jugador creado: `id` 1, `name` `Juan Pérez`, `shirtNumber` 10 y `teamId` 1.

### E2 (R2): Rechazar un alta con nombre de solo espacios y número fuera de rango

- **Dado:** Existe el torneo con id 1, con el equipo A (id 1) sin jugadores.
- **Cuando:** Se solicita el alta de un jugador en el equipo A con el nombre `"   "` y el número de camiseta 0.
- **Entonces:** No se registra el jugador y responde 400 con un `ProblemDetail` cuya propiedad `errors` contiene una entrada para `name` y otra para `shirtNumber`.

### E3 (R2): Rechazar un alta sin nombre ni número

- **Dado:** Existe el torneo con id 1, con el equipo A (id 1) sin jugadores.
- **Cuando:** Se solicita el alta de un jugador en el equipo A sin informar `name` ni `shirtNumber`.
- **Entonces:** No se registra el jugador y responde 400 con un `ProblemDetail` cuya propiedad `errors` contiene una entrada para `name` que informa que el nombre es obligatorio y otra para `shirtNumber` que informa que el número de camiseta es obligatorio.

### E4 (R2): Rechazar un nombre de más de 100 caracteres

- **Dado:** Existe el torneo con id 1, con el equipo A (id 1) sin jugadores.
- **Cuando:** Se solicita el alta de un jugador en el equipo A con un nombre de 101 caracteres y el número de camiseta 10.
- **Entonces:** No se registra el jugador y responde 400 con un `ProblemDetail` cuya propiedad `errors` contiene una entrada para `name` que informa que el nombre no debe superar los 100 caracteres.

### E5 (R2): Rechazar un número de camiseta que no es entero

- **Dado:** Existe el torneo con id 1, con el equipo A (id 1) sin jugadores.
- **Cuando:** Se solicita el alta de un jugador en el equipo A con el nombre `Juan Pérez` y el número de camiseta `10.5`.
- **Entonces:** No se registra el jugador y responde 400 con un `ProblemDetail` cuya propiedad `errors` contiene una entrada para `shirtNumber` que informa que el número de camiseta debe ser un número entero.

### E6 (R2): Rechazar un número de camiseta mayor que 99

- **Dado:** Existe el torneo con id 1, con el equipo A (id 1) sin jugadores.
- **Cuando:** Se solicita el alta de un jugador en el equipo A con el nombre `Juan Pérez` y el número de camiseta 100.
- **Entonces:** No se registra el jugador y responde 400 con un `ProblemDetail` cuya propiedad `errors` contiene una entrada para `shirtNumber` que informa que el número de camiseta debe estar entre 1 y 99.

### E7 (R1, R3): Registrar dos jugadores con el mismo nombre en un equipo

- **Dado:** El equipo A (id 1) del torneo con id 1 tiene registrado el jugador con id 1, nombre `Juan Pérez` y número de camiseta 10.
- **Cuando:** Se solicita el alta de otro jugador con el mismo nombre `Juan Pérez` y número de camiseta 11 en el equipo A del torneo 1.
- **Entonces:** Responde 201 con el jugador creado: `id` 2, `name` `Juan Pérez`, `shirtNumber` 11 y `teamId` 1.

### E8 (R3): Rechazar un número de camiseta repetido en el mismo equipo

- **Dado:** El equipo A (id 1) del torneo con id 1 tiene registrado el jugador con id 1, nombre `Juan Pérez` y número de camiseta 10.
- **Cuando:** Se solicita el alta de otro jugador con nombre `Luis Gómez` y número de camiseta 10 en el equipo A del torneo 1.
- **Entonces:** No se registra el nuevo jugador y responde 409 con un `ProblemDetail` cuyo `detail` es `El equipo con id 1 ya tiene un jugador con el número 10`.

### E9 (R3): Registrar el mismo número de camiseta en otro equipo

- **Dado:** El torneo con id 1 tiene los equipos A (id 1) y B (id 2); el equipo A tiene registrado el jugador con id 1 y número de camiseta 10.
- **Cuando:** Se solicita el alta de un jugador con nombre `Luis Gómez` y número de camiseta 10 en el equipo B del torneo 1.
- **Entonces:** Responde 201 con el jugador creado: `id` 2, `name` `Luis Gómez`, `shirtNumber` 10 y `teamId` 2.

### E10 (R4): Listar los jugadores de un equipo ordenados por número de camiseta

- **Dado:** El torneo con id 1 tiene los equipos A (id 1) y B (id 2). En el equipo A están registrados, en este orden, los jugadores con id 1, nombre `Ana` y número 11; id 2, nombre `Beto` y número 2; e id 3, nombre `Carla` y número 9. En el equipo B está registrado el jugador con id 4, nombre `Diego` y número 5.
- **Cuando:** Se solicita el listado de jugadores del equipo A en el torneo 1.
- **Entonces:** Responde 200 con una lista de tres jugadores, en este orden: primero `id` 2, `name` `Beto`, `shirtNumber` 2 y `teamId` 1; después `id` 3, `name` `Carla`, `shirtNumber` 9 y `teamId` 1; por último `id` 1, `name` `Ana`, `shirtNumber` 11 y `teamId` 1. No incluye al jugador 4 porque pertenece al equipo B.

### E11 (R4): Listar los jugadores de un equipo sin registros

- **Dado:** Existe el torneo con id 1, con el equipo A (id 1) sin jugadores registrados.
- **Cuando:** Se solicita el listado de jugadores del equipo A en el torneo 1.
- **Entonces:** Responde 200 con una lista vacía.

### E12 (R5): Rechazar el alta en un torneo inexistente

- **Dado:** No existe un torneo con id 99.
- **Cuando:** Se solicita el alta de un jugador con nombre `Juan Pérez` y número de camiseta 10 en el equipo con id 1 del torneo 99.
- **Entonces:** No se registra el jugador y responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el torneo con id 99`.

### E13 (R5): Rechazar el listado de un torneo inexistente

- **Dado:** No existe un torneo con id 99.
- **Cuando:** Se solicita el listado de jugadores del equipo con id 1 en el torneo 99.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el torneo con id 99`.

### E14 (R6): Rechazar el alta en un equipo inexistente

- **Dado:** Existe el torneo con id 1, pero no existe un equipo con id 99.
- **Cuando:** Se solicita el alta de un jugador con nombre `Juan Pérez` y número de camiseta 10 en el equipo 99 del torneo 1.
- **Entonces:** No se registra el jugador y responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el equipo con id 99 en el torneo con id 1`.

### E15 (R6): Rechazar el alta en un equipo de otro torneo

- **Dado:** Existen los torneos con ids 1 y 2, y el equipo A con id 1 pertenece al torneo 2.
- **Cuando:** Se solicita el alta de un jugador con nombre `Juan Pérez` y número de camiseta 10 en el equipo A usando la ruta del torneo 1.
- **Entonces:** No se registra el jugador y responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el equipo con id 1 en el torneo con id 1`.

### E16 (R6): Rechazar el listado de un equipo inexistente

- **Dado:** Existe el torneo con id 1, pero no existe un equipo con id 99.
- **Cuando:** Se solicita el listado de jugadores del equipo 99 en el torneo 1.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el equipo con id 99 en el torneo con id 1`.

### E17 (R6): Rechazar el listado de un equipo de otro torneo

- **Dado:** Existen los torneos con ids 1 y 2, y el equipo A con id 1 pertenece al torneo 2.
- **Cuando:** Se solicita el listado de jugadores del equipo A usando la ruta del torneo 1.
- **Entonces:** Responde 404 con un `ProblemDetail` cuyo `detail` es `No existe el equipo con id 1 en el torneo con id 1`.

## Fuera de alcance

- Actualización, eliminación y consulta individual de jugadores.
- Cambio de un jugador de equipo.
- Gestión de torneos y equipos.
- Goleadores, sanciones y alineaciones.
- Paginación, filtros o búsqueda en el listado.

## Preguntas abiertas

- Sin elementos.
