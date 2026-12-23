---
id: tournament
---

# Registro y consulta de torneos de fútbol

## Sesiones

### T1
- Hizo: Creó la persistencia y el alta de torneos con validaciones de entrada, junto con los escenarios E1, E2 y E7.
- Evidencia: `./scripts/verify.sh` terminó con `BUILD SUCCESS`: 21 tests, 0 fallos, 0 errores y 0 omitidos.

### T2
- Hizo: Agregó el listado de torneos ordenado por id y los escenarios E3 y E4.
- Evidencia: `./scripts/verify.sh` terminó con `BUILD SUCCESS`: 23 tests, 0 fallos, 0 errores y 0 omitidos.

### T3
- Hizo: Agregó la consulta de torneos por id, la respuesta 404 para torneos inexistentes y los escenarios E5 y E6.
- Evidencia: `./scripts/verify.sh` terminó con `BUILD SUCCESS`: 25 tests, 0 fallos, 0 errores y 0 omitidos.
