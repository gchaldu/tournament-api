---
description: Crea la verificación de una spec con todas sus tareas hechas.
agent: build
---

OBJETIVO
Creá la verificación de la spec $ARGUMENTS en `sdd/in-progress/$ARGUMENTS/verification.md`.

CONTEXTO
- La plantilla `sdd/templates/verification.md`.
- La spec `sdd/in-progress/$ARGUMENTS/spec.md`.
- Las tareas `sdd/in-progress/$ARGUMENTS/tasks.md`.
- Los tests de `src/test/java/`, para buscar el test de cada escenario.

DECISIONES
- Si `$ARGUMENTS` está vacío, frená y avisá.
- Si en `sdd/in-progress/$ARGUMENTS/tasks.md` queda una tarea sin tildar, frená y avisá.
- Si `sdd/in-progress/$ARGUMENTS/verification.md` ya existe, reemplazalo: vale la última verificación.

LÍMITES
- Escribí únicamente `sdd/in-progress/$ARGUMENTS/verification.md`.

SI FALTA ALGO
Si el script de verificación no llega a ejecutar los tests, frená y documentá el bloqueo: sin resultados no hay verificación.

VERIFICACIÓN
Mostrá la verificación completa con los números de línea.
