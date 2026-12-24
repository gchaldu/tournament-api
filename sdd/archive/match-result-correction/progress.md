---
id: match-result-correction
---

# Corrección del resultado de un partido

## Sesiones

### T1
- Hizo: Implementó la corrección de goles con validación JSON por campo, alcance por torneo, actualización de la entidad existente y respuesta con el partido completo.
- Evidencia: `./scripts/verify.sh` terminó con `BUILD SUCCESS`: 58 tests ejecutados, 0 fallos, 0 errores y 0 omitidos; ArchUnit y PMD dieron verde.

### T2
- Hizo: Verificó con E19 que la tabla de posiciones recalcula estadísticas, puntos y orden con el resultado corregido. El código existente ya cumplía la spec y el design, por lo que no requirió cambios de producción.
- Evidencia: `./scripts/verify.sh` terminó con `BUILD SUCCESS`: 59 tests ejecutados, 0 fallos, 0 errores y 0 omitidos; ArchUnit y PMD dieron verde.
