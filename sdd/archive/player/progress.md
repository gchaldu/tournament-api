---
id: player
---

# Registro y consulta de jugadores de un equipo

## Sesiones

### T1
- Hizo: Creó la tabla `player` con su migración, la entidad, el repository, los DTOs con `@IntegerInRange`, el mapper, la excepción de número repetido, el service y el controller del alta de jugadores, y sumó `player` a `clean.sql`.
- Evidencia: `./scripts/verify.sh` terminó con `BUILD SUCCESS`: 84 tests ejecutados, 0 fallos, 0 errores y 0 omitidos; ArchUnit y PMD dieron verde.

### T2
- Hizo: Agregó el listado de jugadores por equipo con `PlayerRepository.findAllByTeamIdOrderByShirtNumberAsc`, `PlayerService.listPlayers` con la validación de torneo y equipo, y el endpoint `GET` en `PlayerController`.
- Evidencia: `./scripts/verify.sh` terminó con `BUILD SUCCESS`: 89 tests ejecutados, 0 fallos, 0 errores y 0 omitidos; ArchUnit y PMD dieron verde.
