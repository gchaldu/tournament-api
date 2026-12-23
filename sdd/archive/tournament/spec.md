---
id: tournament
status: approved
related:
---

# Registro y consulta de torneos de fútbol

Necesitamos registrar torneos de fútbol y consultarlos. Un torneo tiene nombre, fecha de inicio y fecha de fin. Incluye el alta de un torneo, el listado completo y la consulta por id.

## Requisitos

- R1: Registrar un torneo de fútbol con nombre, fecha de inicio y fecha de fin, y devolver el torneo creado con su id.
- R2: Listar todos los torneos registrados, con el id y los datos de cada torneo.
- R3: Consultar un torneo por id y devolver sus datos.

## Escenarios

### E1 (R1): Registrar un torneo válido

- **Dado:** Se dispone del nombre, la fecha de inicio y la fecha de fin de un torneo con valores válidos.
- **Cuando:** Se solicita el alta del torneo.
- **Entonces:** Responde 201 con el torneo creado, incluyendo su id, nombre, fecha de inicio y fecha de fin.

### E2 (R1): Rechazar un alta sin nombre

- **Dado:** No existen torneos registrados.
- **Cuando:** Se solicita el alta de un torneo con el nombre vacío.
- **Entonces:** No se registra el torneo y se responde 400 con un `ProblemDetail` que tiene un error para el nombre.

### E3 (R2): Listar torneos registrados

- **Dado:** Existen torneos registrados.
- **Cuando:** Se solicita el listado completo de torneos.
- **Entonces:** Responde 200 con todos los torneos registrados, incluyendo el id, nombre, fecha de inicio y fecha de fin de cada uno. Los torneos van ordenados por id, de menor a mayor.

### E4 (R2): Listar torneos sin registros

- **Dado:** No existen torneos registrados.
- **Cuando:** Se solicita el listado completo de torneos.
- **Entonces:** Responde 200 con una lista vacía.

### E5 (R3): Consultar un torneo existente por id

- **Dado:** Existe un torneo con el id consultado.
- **Cuando:** Se solicita la consulta del torneo por id.
- **Entonces:** Responde 200 con el id, nombre, fecha de inicio y fecha de fin del torneo.

### E6 (R3): Consultar un torneo inexistente por id

- **Dado:** No existe un torneo con el id consultado.
- **Cuando:** Se solicita la consulta del torneo por id.
- **Entonces:** Responde 404 con un `ProblemDetail` que informa que el torneo no existe.

### E7 (R1): Rechazar un alta con la fecha de fin anterior a la de inicio

- **Dado:** No existen torneos registrados.
- **Cuando:** Se solicita el alta de un torneo con la fecha de fin anterior a la de inicio.
- **Entonces:** No se registra el torneo y se responde 400 con un `ProblemDetail` que tiene un error para la fecha de fin.

## Fuera de alcance

- Actualización y eliminación de torneos.
- Gestión de equipos y partidos.
- Tabla de posiciones, goleadores y sanciones.

## Preguntas abiertas

- ¿Qué restricciones debe cumplir el nombre: obligatoriedad, longitud y unicidad?
  Respuesta: El nombre es obligatorio. Un valor vacío o con solo espacios no vale. Tiene hasta 100 caracteres. Se puede repetir: dos torneos pueden tener el mismo nombre.
- ¿Qué validaciones deben cumplir las fechas de inicio y fin, incluida su obligatoriedad y el orden entre ambas?
  Respuesta: Las dos fechas son obligatorias. La fecha de fin no puede ser anterior a la de inicio; el mismo día vale. Se aceptan fechas pasadas, para registrar torneos que ya empezaron. Si una fecha no cumple, se responde 400.
- ¿En qué orden deben devolverse los torneos en el listado completo?
  Respuesta: Por id, de menor a mayor.
