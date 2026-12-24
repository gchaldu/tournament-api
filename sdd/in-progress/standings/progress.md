---
id: standings
---

# Tabla de posiciones del torneo

## Sesiones

### T1
- Hizo: Creó la consulta de posiciones con validación del torneo, todos sus equipos, estadísticas iniciales en cero y orden por id, y expuso la lectura de equipos mediante `TeamQueryApi`.
- Evidencia: `./scripts/verify.sh` terminó con `BUILD SUCCESS`; 46 tests, 0 fallos, 0 errores y 0 omitidos, con ArchUnit y PMD verdes.

### T2
- Hizo: Incorporó la lectura de partidos mediante `MatchApi`, el cálculo de estadísticas por equipo y el orden por puntos, diferencia de gol, goles a favor e id.
- Evidencia: `./scripts/verify.sh` terminó con `BUILD SUCCESS`; 50 tests, 0 fallos, 0 errores y 0 omitidos, con ArchUnit y PMD verdes.
