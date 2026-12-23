---
id: match
---

# Registro y consulta de partidos jugados de un torneo

## Sesiones

### T1
- Hizo: Creó la persistencia de partidos y el alta con validaciones de torneo, equipos, goles, fecha y duplicados, cubriendo E1, E4, E5, E6, E7, E8 y E9.
- Evidencia: `./scripts/verify.sh` terminó en `BUILD SUCCESS`: 40 tests, 0 fallos, 0 errores y 0 omitidos.

### T2
- Hizo: Agregó el listado de partidos por torneo con validación de existencia, filtro y orden por fecha e id, cubriendo E2, E3 y E10.
- Evidencia: `./scripts/verify.sh` terminó en `BUILD SUCCESS`: 43 tests, 0 fallos, 0 errores y 0 omitidos.
